package model;
/**
 * @author Lucas Lino, Ryan Henrique, Marco Miguel Borba
 * Classe que representa uma música no sistema.
 * 
 * Herda de Midia e implementa os métodos abstratos específicos para músicas,
 * incluindo informações como artista e duração em segundos.
 * 
 */
public class Musica extends Midia {

    /**
     * Construtor para criar uma nova música.
     * 
     * @param titulo    O título da música
     * @param categoria A categoria/gênero da música (Rock, Pop, etc.)
     * @param duracao   A duração em segundos
     * @param artista   O nome do artista
     */
    public Musica(String titulo, String categoria, String duracao, String artista) {
        super(titulo, categoria, duracao, artista, "Música");
    }

    /**
     * Exibe as informações da música no console.
     * Implementação específica para exibir dados de músicas.
     */
    @Override
    public void exibirInfo() {
        System.out.println("Música: " + getTitulo() + ", Categoria: " + getCategoria() + 
                ", Duração (seg): " + getDuracao() + ", Artista: " + getDetalhes() + 
                ", Caminho: " + getCaminho());
    }

    /**
     * Retorna uma string formatada com os detalhes da música.
     * Inclui emoji 🎵 e formatação específica para músicas.
     * 
     * @return String formatada com título, categoria, artista e duração
     */
    @Override
    public String exibirDetalhes() {
        return "🎵 Música\nTítulo: " + getTitulo() +
               "\nCategoria: " + getCategoria() +
               "\nArtista: " + getDetalhes() +
               "\nDuração: " + getDuracao() + " seg";
    }

    /**
     * Retorna o nome do artista da música.
     * 
     * @return String com o nome do artista
     */
    @Override
    public String detalhesEspecificos() {
        return "Artista: " + getDetalhes();
    }

    /**
     * Converte os dados da música para formato CSV.
     * 
     * Retorna uma string com os dados da música separados por ponto-e-vírgula (;),
     * seguindo o formato: tipo;título;categoria;duração;artista;caminho
     * 
     * @return String formatada em CSV com os dados da música
     */
    @Override
    public String toCSV() {
        return String.join(";",
            getTipo(),
            getTitulo(),
            getCategoria(),
            getDuracao(),
            getDetalhes() != null ? getDetalhes() : "",
            getCaminho() != null ? getCaminho() : ""
        );
    }
}
