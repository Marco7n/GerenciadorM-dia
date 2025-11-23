
package controller;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import model.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import ws.schild.jave.MultimediaObject;
import ws.schild.jave.info.MultimediaInfo;

/**
 * @author Lucas Lino, Ryan Henrique, Marco Miguel Borba
 * Classe responsável por gerenciar as operações de mídias.
 * 
 * Esta classe implementa o padrão Controller/Manager, centralizando
 * as operações de CRUD (Create, Read, Update, Delete) de mídias,
 * além de persistência em CSV e operações com arquivos.
 * 
 */
public class Gerenciador {
    /** Lista de mídias gerenciadas pelo sistema */
    private List<Midia> lista = new ArrayList<>();
    
    /** Nome do arquivo CSV para persistência */
    private final String arquivoCSV = "midias.csv";

    /**
     * Adiciona uma mídia à lista gerenciada.
     * 
     * @param m A mídia a ser adicionada
     */
    public void adicionar(Midia m) {
        lista.add(m);
    }

    /**
     * Remove uma mídia da lista gerenciada.
     * 
     * @param m A mídia a ser removida
     */
    public void remover(Midia m) {
        lista.remove(m);
    }

    /**
     * Retorna todas as mídias gerenciadas.
     * 
     * @return Lista com todas as mídias
     */
    public List<Midia> listarTodas() {
        return lista;
    }

    /**
     * Busca uma mídia pelo título (case-insensitive).
     * 
     * @param titulo O título da mídia a ser buscada
     * @return A mídia encontrada ou null se não existir
     */
    public Midia buscarPorTitulo(String titulo) {
        for (Midia m : lista) {
            if (m.getTitulo().equalsIgnoreCase(titulo)) return m;
        }
        return null;
    }

    /**
     * Salva todas as mídias em um arquivo CSV.
     * 
     * O formato CSV utiliza ponto-e-vírgula como delimitador e contém:
     * tipo;título;categoria;duração;detalhes;caminho
     */
    public void salvarCSV() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(arquivoCSV))) {
            for (Midia m : lista) {
                pw.println(String.join(";",m.getTipo(),m.getTitulo(),m.getCategoria(),
                        String.valueOf(m.getDuracao()),m.getDetalhes() != null ? m.getDetalhes() : "",
                        m.getCaminho() != null ? m.getCaminho() : ""
                ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Carrega as mídias do arquivo CSV.
     * 
     * Limpa a lista atual e carrega os dados do arquivo CSV.
     * Se o arquivo não existir, a operação é ignorada.
     */
    public void carregarCSV() {
        lista.clear();
        File file = new File(arquivoCSV);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] parts = linha.split(";");
                if (parts.length < 6) continue;

                String tipo = parts[0];
                String titulo = parts[1];
                String categoria = parts[2];
                String duracao = parts[3];
                String detalhes = parts[4];
                String caminho = parts[5];

                Midia m = switch (tipo) {
                    case "Filme" -> new Filme(titulo, categoria, duracao, detalhes);
                    case "Música" -> new Musica(titulo, categoria, duracao, detalhes);
                    case "Livro" -> new Livro(titulo, categoria, duracao, detalhes);
                    default -> null;
                };

                if (m != null) {
                    m.setCaminho(caminho);
                    lista.add(m);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Obtém a duração de um arquivo multimídia ou número de páginas de um PDF.
     * 
     * @param arquivo O arquivo a ser analisado
     * @return String com a duração formatada ou número de páginas
     */
    public static String obterDuracaoArquivo(File arquivo) {
        String nome = arquivo.getName().toLowerCase();
        try {
            if (nome.endsWith(".mp3")) return obterDuracaoMP3(arquivo);
            if (nome.endsWith(".mp4") || nome.endsWith(".mkv") || nome.endsWith(".avi"))
                return obterDuracaoVideo(arquivo);
            if (nome.endsWith(".pdf")) return String.valueOf(obterNumeroPaginasPDF(arquivo));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "0 min e 00 seg";
    }

    /**
     * Obtém a duração de um arquivo MP3.
     * 
     * Utiliza a biblioteca JAVE para extrair metadados do arquivo.
     * 
     * @param arquivo O arquivo MP3
     * @return String formatada com minutos:segundos
     */
    public static String obterDuracaoMP3(File arquivo) {
        try {
            MultimediaObject mo = new MultimediaObject(arquivo);
            MultimediaInfo info = mo.getInfo();
            long duracaoMs = info.getDuration();

            long totalSegundos = duracaoMs / 1000;
            long minutos = totalSegundos / 60;
            long segundos = totalSegundos % 60;

            return String.format("%d:%02d", minutos, segundos);
        } catch (Exception e) {
            return "0 min e 00 seg";
        }
    }

    /**
     * Obtém a duração de um arquivo de vídeo.
     * 
     * Suporta formatos MP4, MKV e AVI.
     * 
     * @param arquivo O arquivo de vídeo
     * @return String formatada com minutos:segundos
     */
    public static String obterDuracaoVideo(File arquivo) {
        try {
            MultimediaObject mo = new MultimediaObject(arquivo);
            MultimediaInfo info = mo.getInfo();
            long duracaoMs = info.getDuration();

            long totalSegundos = duracaoMs / 1000;
            long minutos = totalSegundos / 60;
            long segundos = totalSegundos % 60;

            return String.format("%d:%02d", minutos, segundos);
        } catch (Exception e) {
            return "0 min e 00 seg";
        }
    }

    /**
     * Obtém o número de páginas de um arquivo PDF.
     * 
     * @param arquivo O arquivo PDF
     * @return Número de páginas ou 0 em caso de erro
     */
    public static int obterNumeroPaginasPDF(File arquivo) {
        try (PDDocument doc = PDDocument.load(arquivo)) {
            return doc.getNumberOfPages();
        } catch (IOException e) {
            return 0;
        }
    }

    /**
     * Obtém o nome do autor de um arquivo PDF dos metadados.
     * 
     * @param arquivo O arquivo PDF
     * @return Nome do autor ou "Desconhecido"
     */
    public static String obterAutorPDF(File arquivo) {
        try (PDDocument doc = PDDocument.load(arquivo)) {
            String autor = doc.getDocumentInformation().getAuthor();
            return autor != null ? autor : "Desconhecido";
        } catch (IOException e) {
            return "Desconhecido";
        }
    }

    /**
     * Move um arquivo de um local para outro.
     * 
     * Substitui o arquivo de destino se já existir.
     * 
     * @param origem  O arquivo de origem
     * @param destino O local de destino
     * @return true se a operação foi bem-sucedida, false caso contrário
     */
    public static boolean moverArquivo(File origem, File destino) {
        try {
            Files.move(origem.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}