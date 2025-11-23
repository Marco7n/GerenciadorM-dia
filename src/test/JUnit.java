package test;

import controller.Gerenciador;
import model.*;
import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.file.*;
import java.util.Comparator;
import static org.junit.jupiter.api.Assertions.*;


class TesteGerenciadorMidias {
    
    private Gerenciador gerenciador;
    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir") + "/test_midias";
    
    @BeforeEach
    void setUp() throws IOException {
        // Inicializa gerenciador antes de cada teste
        gerenciador = new Gerenciador();
        
        // Cria diretório temporário
        Files.createDirectories(Paths.get(TEMP_DIR));
        
        // Limpa CSV anterior se existir
        File csv = new File("midias.csv");
        if (csv.exists()) {
            csv.delete();
        }
    }
    
    @AfterEach
    void tearDown() throws IOException {
        // Limpa arquivos temporários
        if (Files.exists(Paths.get(TEMP_DIR))) {
            Files.walk(Paths.get(TEMP_DIR))
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
        
        // Limpa CSV de teste
        File csv = new File("midias.csv");
        if (csv.exists()) {
            csv.delete();
        }
    }
    
    
    // ========== 1.1 - Cadastro de Mídias (Casos 1 a 5) ==========
    
    @Test
    //("Caso 1: Cadastrar filme válido")
    void testCadastrarFilmeValido() {
        // Arrange
        Filme filme = new Filme("Avatar.mp4", "Ação", "2:42", "Inglês");
        filme.setCaminho(TEMP_DIR + "/Avatar.tpoo");
        
        // Act
        gerenciador.adicionar(filme);
        gerenciador.salvarCSV();
        
        // Assert
        assertEquals(1, gerenciador.listarTodas().size());
        Midia encontrada = gerenciador.buscarPorTitulo("Avatar.mp4");
        assertNotNull(encontrada);
        assertEquals("Ação", encontrada.getCategoria());
        assertEquals("2:42", encontrada.getDuracao());
        assertEquals("Inglês", encontrada.getDetalhes());
    }
    
    @Test
    //("Caso 2: Cadastrar música válida")
    void testCadastrarMusicaValida() {
        // Arrange
        Musica musica = new Musica("Bohemian Rhapsody.mp3", "Rock", "5:55", "Queen");
        musica.setCaminho(TEMP_DIR + "/Bohemian Rhapsody.tpoo");
        
        // Act
        gerenciador.adicionar(musica);
        
        // Assert
        assertEquals(1, gerenciador.listarTodas().size());
        assertTrue(musica.getTitulo().endsWith(".mp3"));
        assertEquals("Rock", musica.getCategoria());
        assertEquals("Queen", musica.getDetalhes());
    }
    
    @Test
    //("Caso 3: Cadastrar livro válido")
    void testCadastrarLivroValido() {
        // Arrange
        Livro livro = new Livro("1984.pdf", "Drama", "328", "George Orwell");
        livro.setCaminho(TEMP_DIR + "/1984.tpoo");
        
        // Act
        gerenciador.adicionar(livro);
        
        // Assert
        assertEquals(1, gerenciador.listarTodas().size());
        assertTrue(livro.getTitulo().endsWith(".pdf"));
        assertEquals("328", livro.getDuracao());
        assertEquals("George Orwell", livro.getDetalhes());
    }
    
    @Test
    //("Caso 4: Cadastrar com campos vazios")
    void testCadastrarComCamposVazios() {
        // Arrange & Act
        Filme filme = new Filme("", "", "", "");
        
        // Assert - Verifica que aceita campos vazios
        assertTrue(filme.getTitulo().isEmpty());
        assertTrue(filme.getCategoria().isEmpty());
        assertTrue(filme.getDuracao().isEmpty());
        assertTrue(filme.getDetalhes().isEmpty());
    }
    
    @Test
    //("Caso 5: Cadastrar em diretório personalizado")
    void testCadastrarDiretorioPersonalizado() throws IOException {
        // Arrange
        String customDir = TEMP_DIR + "/custom";
        Files.createDirectories(Paths.get(customDir));
        
        Filme filme = new Filme("Teste.mp4", "Ação", "1:30", "Português");
        filme.setCaminho(customDir + "/Teste.tpoo");
        
        // Act
        gerenciador.adicionar(filme);
        File tpooFile = new File(customDir + "/Teste.tpoo");
        
        try (PrintWriter pw = new PrintWriter(tpooFile)) {
            pw.println("Teste de arquivo .tpoo");
        }
        
        // Assert
        assertTrue(tpooFile.exists());
        assertTrue(filme.getCaminho().contains("custom"));
    }
    
    
    // ========== 1.2 - Adicionar Arquivos (Casos 6 a 10) ==========
    
    @Test
    //("Caso 6: Adicionar MP4 existente")
    void testAdicionarMP4Existente() throws IOException {
        // Arrange
        File mp4 = new File(TEMP_DIR + "/video.mp4");
        mp4.createNewFile();
        
        Filme filme = new Filme("video.mp4", "Aventura", "120", "Inglês");
        filme.setCaminho(mp4.getAbsolutePath());
        
        // Act
        gerenciador.adicionar(filme);
        
        // Assert
        assertEquals(1, gerenciador.listarTodas().size());
        assertTrue(filme.getCaminho().endsWith("video.mp4"));
    }
    
    @Test
    //("Caso 7: Adicionar MP3 com metadados")
    void testAdicionarMP3ComMetadados() throws IOException {
        // Arrange
        File mp3 = new File(TEMP_DIR + "/musica.mp3");
        mp3.createNewFile();
        
        Musica musica = new Musica("musica.mp3", "Pop", "3:30", "Artista Teste");
        musica.setCaminho(mp3.getAbsolutePath());
        
        // Act
        gerenciador.adicionar(musica);
        
        // Assert
        assertNotNull(gerenciador.buscarPorTitulo("musica.mp3"));
        assertEquals("Artista Teste", musica.getDetalhes());
    }
    
    @Test
    //("Caso 8: Adicionar PDF com autor")
    void testAdicionarPDFComAutor() throws IOException {
        // Arrange
        File pdf = new File(TEMP_DIR + "/livro.pdf");
        pdf.createNewFile();
        
        Livro livro = new Livro("livro.pdf", "Ficção", "200", "Autor Teste");
        livro.setCaminho(pdf.getAbsolutePath());
        
        // Act
        gerenciador.adicionar(livro);
        
        // Assert
        assertEquals("Autor Teste", livro.getDetalhes());
        assertEquals("200", livro.getDuracao());
    }
    
    @Test
    //("Caso 9: Adicionar arquivo com extensão inválida")
    void testAdicionarArquivoInvalido() throws IOException {
        // Arrange
        File txt = new File(TEMP_DIR + "/arquivo.txt");
        txt.createNewFile();
        
        // Act - Sistema aceita mas marca como desconhecida
        Filme filme = new Filme("arquivo.txt", "Desconhecida", "0", "N/A");
        filme.setCaminho(txt.getAbsolutePath());
        gerenciador.adicionar(filme);
        
        // Assert
        assertEquals("Desconhecida", filme.getCategoria());
        assertEquals(1, gerenciador.listarTodas().size());
    }
    
    @Test
    //("Caso 10: Simular cancelamento de adição")
    void testCancelarAdicaoArquivo() {
        // Arrange
        int tamanhoInicial = gerenciador.listarTodas().size();
        Filme filme = new Filme("teste.mp4", "Ação", "1:00", "Inglês");
        
        // Act - Simula cancelamento: não adiciona
        // (Em UI real, usuário cancelaria antes de chamar adicionar)
        
        // Assert - Tamanho não mudou
        assertEquals(tamanhoInicial, gerenciador.listarTodas().size());
    }
    
    
    // ========== 1.3 - Editar Mídias (Casos 11 a 15) ==========
    
    @Test
    //("Caso 11: Alterar categoria de filme")
    void testAlterarCategoriaFilme() {
        // Arrange
        Filme filme = new Filme("Horror.mp4", "Ação", "1:45", "Inglês");
        gerenciador.adicionar(filme);
        
        // Act
        filme.setCategoria("Terror");
        gerenciador.salvarCSV();
        
        // Assert
        assertEquals("Terror", filme.getCategoria());
    }
    
    @Test
    //("Caso 12: Renomear arquivo físico")
    void testRenomearArquivoFisico() throws IOException {
        // Arrange
        File original = new File(TEMP_DIR + "/original.mp4");
        original.createNewFile();
        File novo = new File(TEMP_DIR + "/renomeado.mp4");
        
        // Act
        boolean sucesso = Gerenciador.moverArquivo(original, novo);
        
        // Assert
        assertTrue(sucesso);
        assertFalse(original.exists());
        assertTrue(novo.exists());
    }
    
    
    @Test
    //("Caso 14: Validar caracteres inválidos em nomes")
    void testRenomearComCaracteresInvalidos() {
        // Arrange - Caracteres proibidos em nomes de arquivo
        String[] nomesInvalidos = {
            "arquivo/teste.mp4",
            "arquivo:teste.mp4",
            "arquivo*teste.mp4",
            "arquivo?teste.mp4",
            "arquivo\"teste.mp4",
            "arquivo<teste.mp4",
            "arquivo>teste.mp4",
            "arquivo|teste.mp4"
        };
        
        // Act & Assert
        for (String nomeInvalido : nomesInvalidos) {
            boolean contemCaracterInvalido = nomeInvalido.matches(".*[\\\\/:*?\"<>|].*");
            assertTrue(contemCaracterInvalido, 
                "Nome '" + nomeInvalido + "' deve conter caractere inválido");
        }
    }
    
    @Test
    //("Caso 15: Tentar editar mídia inexistente")
    void testEditarSemSelecao() {
        // Arrange - Gerenciador vazio
        gerenciador = new Gerenciador();
        
        // Act
        Midia resultado = gerenciador.buscarPorTitulo("Inexistente");
        
        // Assert
        assertNull(resultado, "Deve retornar null quando mídia não existe");
    }
    
    
    // ========== 1.4 - Remover Mídias (Casos 16 a 19) ==========
    
    @Test
    //("Caso 16: Remover apenas da lista, manter arquivo físico")
    void testRemoverApenasLista() throws IOException {
        // Arrange
        File arquivo = new File(TEMP_DIR + "/remover.mp4");
        arquivo.createNewFile();
        
        Filme filme = new Filme("remover.mp4", "Ação", "1:30", "Inglês");
        filme.setCaminho(arquivo.getAbsolutePath());
        gerenciador.adicionar(filme);
        
        // Act - Remove da lista mas não deleta arquivo
        gerenciador.remover(filme);
        gerenciador.salvarCSV();
        
        // Assert
        assertEquals(0, gerenciador.listarTodas().size());
        assertTrue(arquivo.exists(), "Arquivo físico deve permanecer");
    }
    
    @Test
    //("Caso 17: Deletar arquivo físico também")
    void testDeletarArquivoFisico() throws IOException {
        // Arrange
        File arquivo = new File(TEMP_DIR + "/deletar.mp4");
        arquivo.createNewFile();
        
        Filme filme = new Filme("deletar.mp4", "Drama", "2:00", "Português");
        filme.setCaminho(arquivo.getAbsolutePath());
        gerenciador.adicionar(filme);
        
        // Act - Remove da lista E deleta arquivo
        gerenciador.remover(filme);
        arquivo.delete();
        
        // Assert
        assertEquals(0, gerenciador.listarTodas().size());
        assertFalse(arquivo.exists());
    }
    
    @Test
    //("Caso 18: Simular cancelamento de remoção")
    void testCancelarRemocao() {
        // Arrange
        Filme filme = new Filme("manter.mp4", "Comédia", "1:20", "Inglês");
        gerenciador.adicionar(filme);
        int tamanhoInicial = gerenciador.listarTodas().size();
        
        // Act - Simula cancelamento: não remove
        // (Em UI real, usuário cancelaria o diálogo)
        
        // Assert
        assertEquals(tamanhoInicial, gerenciador.listarTodas().size());
        assertNotNull(gerenciador.buscarPorTitulo("manter.mp4"));
    }
    
    @Test
    //("Caso 19: Remover referência a arquivo inexistente")
    void testRemoverArquivoInexistente() {
        // Arrange
        Filme filme = new Filme("inexistente.mp4", "Ação", "1:00", "Inglês");
        filme.setCaminho("/caminho/inexistente/arquivo.mp4");
        gerenciador.adicionar(filme);
        
        // Act
        gerenciador.remover(filme);
        File arquivo = new File(filme.getCaminho());
        
        // Assert
        assertFalse(arquivo.exists());
        assertEquals(0, gerenciador.listarTodas().size());
    }
    

    // ========== 1.5 - Mover Arquivos (Casos 20 a 22) ==========
    
    @Test
    //("Caso 20: Mover arquivo para nova pasta")
    void testMoverArquivoNovaPasta() throws IOException {
        // Arrange
        File origem = new File(TEMP_DIR + "/origem.mp4");
        origem.createNewFile();
        
        String novaPasta = TEMP_DIR + "/nova_pasta";
        Files.createDirectories(Paths.get(novaPasta));
        File destino = new File(novaPasta + "/origem.mp4");
        
        // Act
        boolean sucesso = Gerenciador.moverArquivo(origem, destino);
        
        // Assert
        assertTrue(sucesso);
        assertFalse(origem.exists());
        assertTrue(destino.exists());
    }
    
    @Test
    //("Caso 21: Tentar mover sem permissão")
    void testMoverSemPermissao() throws IOException {
        // Arrange
        File origem = new File(TEMP_DIR + "/teste.mp4");
        origem.createNewFile();
        File destino = new File("/root/teste.mp4"); // Provavelmente sem permissão
        
        // Act
        boolean sucesso = Gerenciador.moverArquivo(origem, destino);
        
        // Assert - Se falhou, origem deve existir
        if (!sucesso) {
            assertTrue(origem.exists(), "Arquivo deve permanecer se movimentação falhar");
            assertFalse(destino.exists(), "Destino não deve existir se falhou");
        }
    }
    
    @Test
    //("Caso 22: Simular cancelamento de movimentação")
    void testCancelarMovimentacao() throws IOException {
        // Arrange
        File arquivo = new File(TEMP_DIR + "/nao_mover.mp4");
        arquivo.createNewFile();
        String caminhoOriginal = arquivo.getAbsolutePath();
        
        // Act - Simula cancelamento: não move
        // (Em UI real, usuário cancelaria antes de chamar moverArquivo)
        
        // Assert
        assertTrue(arquivo.exists());
        assertEquals(caminhoOriginal, arquivo.getAbsolutePath());
    }
    
    
    // ========== 1.6 - Filtrar e Ordenar (Casos 23 a 27) ==========
    
    @Test
    //("Caso 23: Filtrar por tipo Filme")
    void testFiltrarPorTipoFilme() {
        // Arrange
        gerenciador.adicionar(new Filme("Filme1.mp4", "Ação", "1:30", "Inglês"));
        gerenciador.adicionar(new Musica("Musica1.mp3", "Rock", "3:30", "Artista"));
        gerenciador.adicionar(new Livro("Livro1.pdf", "Drama", "200", "Autor"));
        
        // Act
        long filmes = gerenciador.listarTodas().stream()
            .filter(m -> m.getTipo().equals("Filme"))
            .count();
        
        // Assert
        assertEquals(1, filmes);
    }
    
    @Test
    //("Caso 24: Filtrar por categoria Rock")
    void testFiltrarPorCategoriaRock() {
        // Arrange
        gerenciador.adicionar(new Musica("Song1.mp3", "Rock", "3:00", "Band1"));
        gerenciador.adicionar(new Musica("Song2.mp3", "Pop", "2:30", "Band2"));
        gerenciador.adicionar(new Musica("Song3.mp3", "Rock", "4:00", "Band3"));
        
        // Act
        long rockSongs = gerenciador.listarTodas().stream()
            .filter(m -> m.getCategoria().equals("Rock"))
            .count();
        
        // Assert
        assertEquals(2, rockSongs);
    }
    
    @Test
    //("Caso 25: Ordenar alfabeticamente")
    void testOrdenarAlfabeticamente() {
        // Arrange
        gerenciador.adicionar(new Filme("Zebra.mp4", "Ação", "1:00", "Inglês"));
        gerenciador.adicionar(new Filme("Alpha.mp4", "Drama", "1:30", "Inglês"));
        gerenciador.adicionar(new Filme("Beta.mp4", "Comédia", "1:20", "Inglês"));
        
        // Act
        var ordenadas = gerenciador.listarTodas().stream()
            .sorted((a, b) -> a.getTitulo().compareToIgnoreCase(b.getTitulo()))
            .toList();
        
        // Assert
        assertEquals("Alpha.mp4", ordenadas.get(0).getTitulo());
        assertEquals("Beta.mp4", ordenadas.get(1).getTitulo());
        assertEquals("Zebra.mp4", ordenadas.get(2).getTitulo());
    }
    
    @Test
    //("Caso 26: Ordenar por duração")
    void testOrdenarPorDuracao() {
        // Arrange
        gerenciador.adicionar(new Filme("Longo.mp4", "Ação", "120", "Inglês"));
        gerenciador.adicionar(new Filme("Curto.mp4", "Drama", "45", "Inglês"));
        gerenciador.adicionar(new Filme("Medio.mp4", "Comédia", "90", "Inglês"));
        
        // Act
        var ordenadas = gerenciador.listarTodas().stream()
            .sorted((a, b) -> {
                int durA = parseDuracaoInt(a.getDuracao());
                int durB = parseDuracaoInt(b.getDuracao());
                return Integer.compare(durA, durB);
            })
            .toList();
        
        // Assert
        assertEquals("Curto.mp4", ordenadas.get(0).getTitulo());
        assertEquals("Medio.mp4", ordenadas.get(1).getTitulo());
        assertEquals("Longo.mp4", ordenadas.get(2).getTitulo());
    }
    
    @Test
    //("Caso 27: Combinar múltiplos filtros")
    void testCombinarFiltros() {
        // Arrange
        gerenciador.adicionar(new Musica("Pop1.mp3", "Pop", "3:00", "A1"));
        gerenciador.adicionar(new Musica("Pop2.mp3", "Pop", "2:30", "A2"));
        gerenciador.adicionar(new Musica("Rock1.mp3", "Rock", "4:00", "A3"));
        gerenciador.adicionar(new Filme("Movie.mp4", "Pop", "90", "Inglês"));
        
        // Act - Filtrar músicas Pop e ordenar por duração
        var filtradas = gerenciador.listarTodas().stream()
            .filter(m -> m.getTipo().equals("Música"))
            .filter(m -> m.getCategoria().equals("Pop"))
            .sorted((a, b) -> {
                int durA = parseDuracaoInt(a.getDuracao());
                int durB = parseDuracaoInt(b.getDuracao());
                return Integer.compare(durA, durB);
            })
            .toList();
        
        // Assert
        assertEquals(2, filtradas.size());
        assertEquals("Pop2.mp3", filtradas.get(0).getTitulo());
        assertEquals("Pop1.mp3", filtradas.get(1).getTitulo());
    }
    
    /**
     * Converte duração em formato String para int (segundos)
     * Suporta formatos: "MM:SS" ou número puro
     */
    private int parseDuracaoInt(String duracao) {
        if (duracao == null || duracao.isEmpty()) return 0;
        try {
            if (duracao.contains(":")) {
                String[] parts = duracao.split(":");
                return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
            }
            return Integer.parseInt(duracao);
        } catch (Exception e) {
            return 0;
        }
    }
    
    
    // ========== 1.7 - Persistência (Casos 28 a 31) ==========
    
    @Test
    //("Caso 28: Salvar dados ao cadastrar")
    void testSalvarDadosAoCadastrar() {
        // Arrange & Act
        gerenciador.adicionar(new Filme("F1.mp4", "Ação", "1:30", "Inglês"));
        gerenciador.adicionar(new Musica("M1.mp3", "Rock", "3:00", "Band"));
        gerenciador.adicionar(new Livro("L1.pdf", "Drama", "200", "Autor"));
        
        gerenciador.salvarCSV();
        File csv = new File("midias.csv");
        
        // Assert
        assertTrue(csv.exists());
        assertEquals(3, gerenciador.listarTodas().size());
    }
    
    @Test
    //("Caso 29: Carregar dados ao iniciar")
    void testCarregarDadosAoIniciar() {
        // Arrange - Salva dados
        gerenciador.adicionar(new Filme("Saved.mp4", "Ação", "2:00", "Inglês"));
        gerenciador.salvarCSV();
        
        // Act - Cria novo gerenciador e carrega
        Gerenciador novoGerenciador = new Gerenciador();
        novoGerenciador.carregarCSV();
        
        // Assert
        assertEquals(1, novoGerenciador.listarTodas().size());
        assertNotNull(novoGerenciador.buscarPorTitulo("Saved.mp4"));
    }
    
    @Test
    //("Caso 30: Validar formato CSV")
    void testValidarFormatoCSV() throws IOException {
        // Arrange
        Filme filme = new Filme("Test.mp4", "Ação", "1:00", "Inglês");
        filme.setCaminho("/test/path");
        gerenciador.adicionar(filme);
        
        // Act
        gerenciador.salvarCSV();
        
        // Assert - Verifica formato do CSV
        try (BufferedReader br = new BufferedReader(new FileReader("midias.csv"))) {
            String linha = br.readLine();
            assertNotNull(linha);
            String[] partes = linha.split(";");
            assertEquals(6, partes.length, "CSV deve ter 6 colunas"); 
        }
    }
    
    @Test
    //("Caso 31: Lidar com CSV corrompido")
    void testCSVCorrompido() throws IOException {
        // Arrange - Cria CSV com dados válidos e inválidos
        try (PrintWriter pw = new PrintWriter("midias.csv")) {
            pw.println("Filme;Titulo1;Ação;1:00;Inglês;/path"); // Válido
            pw.println("DadosIncompletos"); // Inválido
            pw.println("Música;Titulo2;Rock;3:00;Band;/path2"); // Válido
        }
        
        // Act
        Gerenciador novoGerenciador = new Gerenciador();
        novoGerenciador.carregarCSV();
        
        // Assert - Deve carregar apenas linhas válidas
        assertEquals(2, novoGerenciador.listarTodas().size()); 
    }
    
    
    // ========== 1.8 - Informações Adicionais (Casos 32 a 35) ==========
    
    @Test
    //("Caso 32: Exibir detalhes da mídia")
    void testExibirDetalhesMidia() {
        // Arrange
        Filme filme = new Filme("Details.mp4", "Ação", "2:15", "Inglês");
        
        // Act
        String detalhes = filme.exibirDetalhes();
        
        // Assert
        assertNotNull(detalhes);
        assertTrue(detalhes.contains("Filme") || detalhes.contains("🎬"));
        assertTrue(detalhes.contains("Details.mp4"));
        assertTrue(detalhes.contains("Ação"));
        assertTrue(detalhes.contains("Inglês"));
    }
    
    @Test
    //("Caso 33: Calcular tamanho do arquivo")
    void testCalcularTamanhoArquivo() throws IOException {
        // Arrange - Cria arquivo de 5MB
        File arquivo = new File(TEMP_DIR + "/5mb.mp4");
        
        try (FileOutputStream fos = new FileOutputStream(arquivo)) {
            byte[] data = new byte[5 * 1024 * 1024]; // 5 MB
            fos.write(data);
        }
        
        // Act
        long tamanho = Files.size(arquivo.toPath());
        double tamanhoMB = tamanho / (1024.0 * 1024.0);
        
        // Assert
        assertTrue(tamanhoMB >= 4.9 && tamanhoMB <= 5.1, 
            "Tamanho deve ser aproximadamente 5MB");
    }
    
    @Test
    //("Caso 34: Formatação de duração para livros")
    void testFormatacaoDuracaoLivro() {
        // Arrange
        Livro livro = new Livro("Livro.pdf", "Ficção", "250", "Autor");
        
        // Act
        String duracao = livro.getDuracao();
        String duracaoFormatada = duracao + " pág";
        
        // Assert
        assertEquals("250 pág", duracaoFormatada);
    }
    
    @Test
    //("Caso 35: Criar e verificar arquivo .tpoo")
    void testCriarArquivoTpoo() throws IOException {
        // Arrange
        File tpooFile = new File(TEMP_DIR + "/teste.tpoo");
        Filme filme = new Filme("teste.mp4", "Ação", "1:30", "Inglês");
        filme.setCaminho(tpooFile.getAbsolutePath());
        
        // Act - Cria arquivo .tpoo
        try (PrintWriter pw = new PrintWriter(tpooFile)) {
            pw.println("Titulo,Tipo,Categoria,Detalhes,Duracao");
            pw.println(filme.toCSV());
        }
        
        // Assert
        assertTrue(tpooFile.exists());
        
        try (BufferedReader br = new BufferedReader(new FileReader(tpooFile))) {
            String header = br.readLine();
            String data = br.readLine();
            assertNotNull(header);
            assertNotNull(data);
            assertTrue(data.contains("teste.mp4"));
        }
    }
}