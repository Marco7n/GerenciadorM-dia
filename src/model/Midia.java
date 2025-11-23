/**
 * Pacote model - Contém as classes de domínio do sistema de gerenciamento de mídias.
 * 
 * Este pacote define a hierarquia de classes que representam diferentes tipos de mídias
 * (Filmes, Músicas e Livros), além da classe abstrata base Midia.
 */
package model;

/**
 * @author Lucas Lino, Ryan Henrique, Marco Miguel Borba
 * Classe abstrata que representa uma mídia genérica no sistema.
 * 
 * Esta classe serve como base para todos os tipos específicos de mídia,
 * contendo atributos e métodos comuns a todas as mídias.
 * 
 */
public abstract class Midia {
    /** Título da mídia */
    private String titulo;
    
    /** Categoria/gênero da mídia (ex: Ação, Rock, Drama) */
    private String categoria;
    
    /** Duração da mídia (minutos para vídeos/músicas, páginas para livros) */
    private String duracao;
    
    /** Informações específicas (artista, idioma, autor) */
    private String detalhes;
    
    /** Caminho completo do arquivo no sistema de arquivos */
    private String caminho;
    
    /** Tipo da mídia (Filme, Música, Livro) */
    private String tipo;
    
    /** Tamanho do arquivo em bytes */
    private long tamanhoBytes;

    /**
     * Construtor para inicializar uma mídia com seus atributos básicos.
     * Todos os parâmetros nulos são convertidos para strings vazias para evitar NullPointerException.
     * 
     * @param titulo    O título da mídia (null será convertido para "")
     * @param categoria A categoria/gênero da mídia (null será convertido para "")
     * @param duracao   A duração ou número de páginas (null será convertido para "")
     * @param detalhes  Informações adicionais específicas (null será convertido para "")
     * @param tipo      O tipo da mídia (Filme, Música, Livro) (null será convertido para "")
     */
    public Midia(String titulo, String categoria, String duracao, String detalhes, String tipo) {
        this.titulo = titulo != null ? titulo : "";
        this.categoria = categoria != null ? categoria : "";
        this.duracao = duracao != null ? duracao : "";
        this.detalhes = detalhes != null ? detalhes : "";
        this.tipo = tipo != null ? tipo : "";
        this.caminho = "";
    }

  
    public String getTitulo() {
        return titulo;
    }


    public String getCategoria() {
        return categoria;
    }

    public String getDuracao() {
        return duracao;
    }

 
    public String getDetalhes() {
        return detalhes;
    }

  
    public String getCaminho() {
        return caminho;
    }

    public String getTipo() {
        return tipo;
    }

  
    public long getTamanhoBytes() {
        return tamanhoBytes;
    }

   
    public void setTamanhoBytes(long tamanhoBytes) {
        this.tamanhoBytes = tamanhoBytes;
    }

    
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

  
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

  
    public void setDuracao(String duracao) {
        this.duracao = duracao;
    }

  
    public void setDetalhes(String detalhes) {
        this.detalhes = detalhes;
    }

  
    public void setCaminho(String caminho) {
        this.caminho = caminho;
    }

    /**
     * Exibe as informações da mídia no console.
     * Método abstrato que deve ser implementado pelas subclasses.
     */
    public abstract void exibirInfo();

    /**
     * Retorna uma string formatada com os detalhes da mídia para exibição.
     * Método abstrato que deve ser implementado pelas subclasses.
     * 
     * @return String formatada com os detalhes da mídia
     */
    public abstract String exibirDetalhes();

    /**
     * Retorna os detalhes específicos do tipo de mídia.
     * Método abstrato que deve ser implementado pelas subclasses.
     * 
     * @return String com os detalhes específicos (artista, idioma ou autor)
     */
    public abstract String detalhesEspecificos();

    /**
     * Converte os dados da mídia para formato CSV.
     * Método abstrato que deve ser implementado pelas subclasses para
     * permitir a serialização dos dados em formato CSV.
     * 
     * @return String com os dados da mídia em formato CSV
     */
    public abstract String toCSV();
}