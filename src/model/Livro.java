package model;

/**
 * @author Lucas Lino, Ryan Henrique, Marco Miguel Borba
 * Classe que representa um Livro no sistema de gerenciamento de mídias.
 * Estende a classe abstrata Midia e implementa seus métodos específicos.
 *
 */
public class Livro extends Midia {

    /**
     * Construtor da classe Livro.
     *
     * @param titulo O título do livro
     * @param categoria A categoria do livro (ex: Ficção, Romance, Técnico)
     * @param duracao O número de páginas do livro
     * @param autores O(s) autor(es) do livro
     */
    public Livro(String titulo, String categoria, String duracao, String autores) {
        super(titulo, categoria, duracao, autores, "Livro");
    }

    /**
     * Exibe as informações do livro no console.
     * Inclui título, categoria, número de páginas, autores e caminho do arquivo.
     */
    @Override
    public void exibirInfo() {
        System.out.println("Livro: " + getTitulo() + ", Categoria: " + getCategoria() + ", Páginas: " + getDuracao()
                + ", Autores: " + getDetalhes() + ", Caminho: " + getCaminho());
    }

    /**
     * Retorna uma string formatada com os detalhes completos do livro.
     * Inclui título, categoria, autores e número de páginas.
     *
     * @return String formatada com os detalhes do livro
     */
    @Override
    public String exibirDetalhes() {
        return "📖 Livro\nTítulo: " + getTitulo() +
               "\nCategoria: " + getCategoria() +
               "\nAutores: " + getDetalhes() +
               "\nNúmero de páginas: " + (String)getDuracao();
    }
   
       /**
     * Converte os dados do livro para formato CSV.
     * 
     * Retorna uma string com os dados do livro separados por vírgula,
     * seguindo o formato: título,categoria,autores,páginas
     * 
     * Este formato é usado para criar arquivos .tpoo e exportar dados.
     * Note que o formato é diferente do CSV principal (midias.csv) que usa ponto-e-vírgula.
     * 
     * @return String formatada em CSV com os dados do livro
     */
    @Override
    public String toCSV() {
        return getTitulo() + "," + getCategoria() + "," + 
               getDetalhes() + "," + getDuracao();
    }


    /**
     * Retorna o(s) nome(s) do(s) autor(es) do livro.
     *
     * @return String no formato "Autores: [nome dos autores]"
     */
    @Override
    public String detalhesEspecificos() {
        return "Autores: " + getDetalhes();
    }
}

