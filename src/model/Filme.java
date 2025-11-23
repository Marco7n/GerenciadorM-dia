package model;
/**
 * @author Lucas Lino, Ryan Henrique, Marco Miguel Borba
 * Classe que representa um filme no sistema.
 * 
 * Herda de Midia e implementa os métodos abstratos específicos para filmes,
 * incluindo informações como idioma e duração em minutos.
 * 
 */
public class Filme extends Midia {

    /**
     * Construtor para criar um novo filme.
     * 
     * @param titulo    O título do filme
     * @param categoria A categoria/gênero do filme
     * @param duracao   A duração em minutos
     * @param idioma    O idioma do filme
     */
    public Filme(String titulo, String categoria, String duracao, String idioma) {
        super(titulo, categoria, duracao, idioma, "Filme");
    }

    /**
     * Exibe as informações do filme no console.
     * Implementação específica para exibir dados de filmes.
     */
    @Override
    public void exibirInfo() {
        System.out.println("Filme: " + getTitulo() + ", Categoria: " + getCategoria() + 
                ", Duração (min): " + getDuracao() + ", Idioma: " + getDetalhes() + 
                ", Caminho: " + getCaminho());
    }

    /**
     * Retorna uma string formatada com os detalhes do filme.
     *  formatação específica para filmes.
     * 
     * @return String formatada com título, categoria, idioma e duração
     */
    @Override
    public String exibirDetalhes() {
        return "🎬 Filme\nTítulo: " + getTitulo() +
               "\nCategoria: " + getCategoria() +
               "\nIdioma: " + getDetalhes() +
               "\nDuração: " + getDuracao() + " seg";
    }

       /**
     * Converte os dados do filme para formato CSV.
     * 
     * Retorna uma string com os dados do filme separados por vírgula,
     * seguindo o formato: título,tipo,categoria,idioma,duração
     * 
     * Este formato é usado para criar arquivos .tpoo e exportar dados.
     * 
     * @return String formatada em CSV com os dados do filme
     */
    @Override
    public String toCSV() {
        return getTitulo() + "," + getTipo() + "," + getCategoria() + "," + 
               getDetalhes() + "," + getDuracao();
    }

    /**
     * Retorna o idioma do filme.
     * 
     * @return String com o idioma do filme
     */
    @Override
    public String detalhesEspecificos() {
        return "Idioma: " + getDetalhes();
    }
}

