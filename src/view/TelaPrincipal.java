package view;

import controller.Gerenciador;
import model.Midia;
import model.Musica;
import model.Filme;
import model.Livro;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Classe que representa a tela principal do sistema de gerenciamento de mídias.
 * 
 * Esta classe implementa a interface gráfica completa do sistema, incluindo: -
 * Tabela de exibição de mídias - Filtros por tipo e categoria - Ordenação por
 * título ou duração - Botões para todas as operações CRUD - Diálogos para
 * cadastro e edição de mídias
 * 
 * A interface utiliza Swing e segue o padrão de design MVC, onde esta classe
 * atua como View e Controller, delegando operações de dados para o Gerenciador.
 * 
 * @author Lucas Lino, Ryan Henrique, Marco Miguel Borba
 */
public class TelaPrincipal extends JFrame {
	/** Instância do gerenciador de mídias para operações de dados */
	private Gerenciador gerenciador;

	/** Tabela que exibe as mídias cadastradas */
	private JTable tabela;

	/** Modelo da tabela para manipulação de dados */
	private DefaultTableModel modelo;

	/** Combo box para filtrar por formato/tipo de mídia */
	private JComboBox<String> comboFormato;

	/** Combo box para filtrar por categoria */
	private JComboBox<String> comboCategoria;

	/** Radio button para ordenação alfabética */
	private JRadioButton ordenarTitulo;

	/** Radio button para ordenação por duração */
	private JRadioButton ordenarDuracao;

	/** Grupo de botões para garantir seleção exclusiva de ordenação */
	private ButtonGroup grupoOrdenacao;

	/**
	 * Converte uma string de duração para valor numérico.
	 * 
	 * Suporta os seguintes formatos: - "3:45" (minutos:segundos) → 225 segundos -
	 * "250 pág" (páginas) → 250 - "180" (número simples) → 180
	 * 
	 * @param d String com a duração a ser convertida
	 * @return Valor numérico da duração, ou 0 se inválido ou vazio
	 */
	private double parseDuracao(String d) {
		if (d == null || d.isBlank())
			return 0;
		d = d.replace(" pág", "").trim();
		try {
			if (d.contains(":")) {
				String[] p = d.split(":");
				return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
			}
			return Double.parseDouble(d);
		} catch (Exception e) {
			return 0;
		}
	}

	/**
	 * Construtor da tela principal.
	 * 
	 * Inicializa todos os componentes da interface, incluindo: - Configuração da
	 * janela (tamanho, título, operação de fechamento) - Criação dos painéis
	 * (filtros, tabela, botões) - Carregamento dos dados do CSV - Aplicação do tema
	 * escuro
	 */
	public TelaPrincipal() {
		gerenciador = new Gerenciador();
		setTitle("Gerenciador de Mídias - TPOO");
		setSize(1100, 700);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		JPanel p = new JPanel(new BorderLayout(10, 10));
		p.setBorder(new EmptyBorder(15, 15, 15, 15));
		p.setBackground(Tema.BG_ESCURO);
		p.add(criarPainelFiltros(), BorderLayout.NORTH);
		p.add(criarPainelTabela(), BorderLayout.CENTER);
		p.add(criarPainelBotoes(), BorderLayout.SOUTH);
		add(p);

		gerenciador.carregarCSV();
		atualizarTabela();
		Tema.aplicarTemaEscuro();
	}

	/**
	 * Cria o painel de filtros e ordenação.
	 * 
	 * O painel contém: - Combo box para filtrar por formato (Todos, Filme, Música,
	 * Livro) - Combo box para filtrar por categoria - Radio buttons para ordenação
	 * (dbética ou por Duração) - Botão de atualizar
	 * 
	 * Todos os componentes são configurados com listeners para atualizar
	 * automaticamente a tabela quando modificados.
	 * 
	 * @return JPanel configurado com os filtros e controles de ordenação
	 */
	private JPanel criarPainelFiltros() {
		JPanel painel = new JPanel(new BorderLayout(10, 5));
		painel.setBackground(Tema.BG_MEDIO);
		painel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDA),new EmptyBorder(10, 10, 10, 10)));

		JPanel painelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
		painelFiltros.setBackground(Tema.BG_MEDIO);

		comboFormato = new JComboBox<>(new String[] { "Todos", "Filme", "Música", "Livro" });
		comboCategoria = new JComboBox<>(new String[] { "Todas", "Ação", "Aventura", "Drama", "Rock", "Pop", "Terror", "Desconhecida" });
		Tema.estilizarComboBox(comboFormato);
		Tema.estilizarComboBox(comboCategoria);

		JLabel lblFormato = Tema.criarLabel("Formato:");
		JLabel lblCategoria = Tema.criarLabel("Categoria:");

		painelFiltros.add(lblFormato);
		painelFiltros.add(comboFormato);
		painelFiltros.add(Box.createHorizontalStrut(10));
		painelFiltros.add(lblCategoria);
		painelFiltros.add(comboCategoria);

		JPanel painelOrdenacao = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
		painelOrdenacao.setBackground(Tema.BG_MEDIO);

		ordenarTitulo = new JRadioButton("Ordem Alfabética", true);
		ordenarDuracao = new JRadioButton("Ordem por Duração");
		ordenarTitulo.setBackground(Tema.BG_MEDIO);
		ordenarDuracao.setBackground(Tema.BG_MEDIO);
		ordenarTitulo.setForeground(Tema.TEXTO);
		ordenarDuracao.setForeground(Tema.TEXTO);

		grupoOrdenacao = new ButtonGroup();
		grupoOrdenacao.add(ordenarTitulo);
		grupoOrdenacao.add(ordenarDuracao);

		painelOrdenacao.add(ordenarTitulo);
		painelOrdenacao.add(ordenarDuracao);

		JButton btnAtualizar = Tema.criarBotao("🔄 Atualizar", Tema.DESTAQUE);
		painelOrdenacao.add(Box.createHorizontalStrut(20));
		painelOrdenacao.add(btnAtualizar);

		painel.add(painelFiltros, BorderLayout.NORTH);
		painel.add(painelOrdenacao, BorderLayout.CENTER);

		btnAtualizar.addActionListener(e -> atualizarTabela());
		comboFormato.addActionListener(e -> atualizarTabela());
		comboCategoria.addActionListener(e -> atualizarTabela());
		ordenarTitulo.addActionListener(e -> atualizarTabela());
		ordenarDuracao.addActionListener(e -> atualizarTabela());

		return painel;
	}

	/**
	 * Cria o painel contendo a tabela de mídias.
	 * 
	 * Configura a tabela com: - Modelo não editável - Colunas: Tipo, Título,
	 * Categoria, Duração, Caminho - Scroll pane para navegação - Estilo visual
	 * personalizado
	 * 
	 * @return JPanel contendo a tabela dentro de um JScrollPane
	 */
	private JPanel criarPainelTabela() {
		JPanel painel = new JPanel(new BorderLayout());
		painel.setBackground(Tema.BG_MEDIO);
		painel.setBorder(BorderFactory.createLineBorder(Tema.BORDA));

		modelo = new DefaultTableModel(new Object[] { "Tipo", "Título", "Categoria", "Duração", "Caminho" }, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tabela = new JTable(modelo);
		Tema.estilizarTabela(tabela);

		JScrollPane scrollPane = new JScrollPane(tabela);
		scrollPane.getViewport().setBackground(new Color(50, 50, 50));
		scrollPane.setBorder(BorderFactory.createLineBorder(Tema.BORDA));

		painel.add(scrollPane, BorderLayout.CENTER);
		return painel;
	}

	/**
	 * Cria o painel de botões de ação.
	 * 
	 * Organiza os botões em um grid 2x4 com as seguintes funcionalidades: -
	 * Cadastrar Nova: Cria uma nova mídia sem arquivo existente - Adicionar
	 * Arquivo: Importa um arquivo existente do sistema - Exibir Info: Mostra
	 * detalhes completos da mídia selecionada - Alterar Nome: Renomeia o arquivo
	 * físico da mídia - Alterar Categoria: Modifica apenas a categoria da mídia -
	 * Mover Arquivo: Move o arquivo para outro diretório - Remover: Remove da lista
	 * ou deleta o arquivo físico
	 * 
	 * @return JPanel com todos os botões de ação configurados
	 */
	private JPanel criarPainelBotoes() {
		JPanel painelGeral = new JPanel(new BorderLayout(10, 10));
		painelGeral.setBackground(Tema.BG_ESCURO);

		JPanel painelAcoes = new JPanel(new GridLayout(2, 4, 10, 10));
		painelAcoes.setBackground(Tema.BG_MEDIO);
		painelAcoes.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDA),
				new EmptyBorder(10, 10, 10, 10)));

		JButton btnCadastrarNova = Tema.criarBotao("Cadastrar Nova", new Color(0, 0, 0));
		JButton btnAdicionar = Tema.criarBotao("Adicionar Arquivo", new Color(0, 0, 0));
		JButton btnExibir = Tema.criarBotao("Exibir Info", new Color(0, 0, 0));
		JButton btnAlterarNome = Tema.criarBotao("Alterar Nome", new Color(0, 0, 0));
		JButton btnAlterarCategoria = Tema.criarBotao("Alterar Categoria", new Color(0, 0, 0));
		JButton btnMover = Tema.criarBotao("Mover Arquivo", new Color(0, 8, 0));
		JButton btnRemover = Tema.criarBotao("Remover", new Color(0, 9, 0));

		painelAcoes.add(btnCadastrarNova);
		painelAcoes.add(btnAdicionar);
		painelAcoes.add(btnExibir);
		painelAcoes.add(btnAlterarNome);
		painelAcoes.add(btnAlterarCategoria);
		painelAcoes.add(btnMover);
		painelAcoes.add(btnRemover);

		btnCadastrarNova.addActionListener(e -> cadastrarMidiaNova());
		btnAdicionar.addActionListener(e -> adicionarMidia());
		btnRemover.addActionListener(e -> removerMidia());
		btnMover.addActionListener(e -> moverMidia());
		btnAlterarCategoria.addActionListener(e -> alterarCategoria());
		btnExibir.addActionListener(e -> exibirMidia());
		btnAlterarNome.addActionListener(e -> alterarNome());

		painelGeral.add(painelAcoes, BorderLayout.CENTER);
		return painelGeral;
	}

	/**
	 * Atualiza a tabela aplicando filtros e ordenação.
	 * 
	 * Este método: 1. Limpa a tabela atual 2. Obtém os filtros selecionados (tipo e
	 * categoria) 3. Filtra as mídias usando Streams 4. Aplica ordenação (alfabética
	 * ou por duração) 5. Formata e adiciona as linhas na tabela
	 * 
	 * É chamado automaticamente quando filtros ou ordenação mudam, e manualmente
	 * após operações CRUD.
	 */
	private void atualizarTabela() {
		modelo.setRowCount(0);
		String filtroTipo = comboFormato.getSelectedItem().toString();
		String filtroCategoria = comboCategoria.getSelectedItem().toString();
		boolean ordenarPorDuracao = ordenarDuracao.isSelected();

		List<Midia> filtradas = gerenciador.listarTodas().stream()
				.filter(m -> filtroTipo.equals("Todos") || m.getTipo().equalsIgnoreCase(filtroTipo))
				.filter(m -> filtroCategoria.equals("Todas") || m.getCategoria().equalsIgnoreCase(filtroCategoria))
				.sorted((a, b) -> {
					if (ordenarPorDuracao) {
						double durA = parseDuracao(a.getDuracao());
						double durB = parseDuracao(b.getDuracao());
						return Double.compare(durA, durB);
					}
					return a.getTitulo().compareToIgnoreCase(b.getTitulo());
				}).collect(Collectors.toList());

		for (Midia m : filtradas) {
			String duracaoFormatada = formatarDuracao(m.getDuracao(), m.getTipo());
			modelo.addRow(
					new Object[] { m.getTipo(), m.getTitulo(), m.getCategoria(), duracaoFormatada, m.getCaminho() });
		}
	}

	/**
	 * Abre diálogo para cadastrar uma nova mídia sem arquivo existente.
	 * 
	 * Permite ao usuário: - Definir nome, tipo, categoria, duração e detalhes -
	 * Escolher local de salvamento - Cria arquivo .tpoo com metadados - Adiciona ao
	 * sistema e salva no CSV
	 * 
	 * Validações: - Todos os campos são obrigatórios - Local de salvamento deve ser
	 * selecionado
	 */
	private void cadastrarMidiaNova() {
		JPanel panel = Tema.criarPainelEscuro();

		JTextField tfNome = Tema.criarTextField();
		JComboBox<String> comboTipo = new JComboBox<>(new String[] { "Filme", "Música", "Livro" });
		Tema.estilizarComboBox(comboTipo);
		JTextField tfCategoria = Tema.criarTextField();
		JTextField tfDuracao = Tema.criarTextField();
		JTextField tfDetalhes = Tema.criarTextField();
		JLabel lblLocal = Tema.criarLabel("C:\\Users\\user\\Documents");
		JButton btnEscolherLocal = Tema.criarBotao("Escolher Local", Tema.DESTAQUE);
		btnEscolherLocal.setPreferredSize(new Dimension(140, 30));

		panel.add(Tema.criarLabel("Nome do Arquivo:"));
		panel.add(tfNome);
		panel.add(Tema.criarLabel("Tipo:"));
		panel.add(comboTipo);
		panel.add(Tema.criarLabel("Categoria:"));
		panel.add(tfCategoria);
		panel.add(Tema.criarLabel("Duração (ex: 3:45):"));
		panel.add(tfDuracao);
		panel.add(Tema.criarLabel("Detalhes (Artista/Idioma/Autor):"));
		panel.add(tfDetalhes);
		panel.add(Tema.criarLabel("Local de Salvamento:"));
		panel.add(btnEscolherLocal);
		panel.add(new JLabel(""));
		panel.add(lblLocal);

		final File[] localEscolhido = { new File("C:\\Users\\user\\Documents") }; //path padrao

		btnEscolherLocal.addActionListener(e -> {
			JFileChooser chooser = new JFileChooser();
			chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
			if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
				localEscolhido[0] = chooser.getSelectedFile();
				lblLocal.setText(localEscolhido[0].getAbsolutePath());
			}
		});

		int resultado = JOptionPane.showConfirmDialog(this, panel, "Cadastrar Nova Mídia", JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);

		if (resultado == JOptionPane.OK_OPTION) {
			String nome = tfNome.getText().trim();
			String tipo = (String) comboTipo.getSelectedItem();
			String categoria = tfCategoria.getText().trim();
			String duracao = tfDuracao.getText().trim();
			String detalhes = tfDetalhes.getText().trim();

			if (nome.isEmpty() || categoria.isEmpty() || duracao.isEmpty() || detalhes.isEmpty()
					|| localEscolhido[0] == null) {
				JOptionPane.showMessageDialog(this, "Preencha todos os campos e escolha um local!");
				return;
			}

			String extensaoOriginal = switch (tipo) {
			case "Filme" -> ".mp4";
			case "Música" -> ".mp3";
			case "Livro" -> ".pdf";
			default -> ".txt";
			};

			String nomeComExtensao = nome + extensaoOriginal;
			File arquivoTpoo = new File(localEscolhido[0], nome + ".tpoo");

			try {
				Midia m = switch (tipo) {
				case "Filme" -> new Filme(nomeComExtensao, categoria, duracao, detalhes);
				case "Música" -> new Musica(nomeComExtensao, categoria, duracao, detalhes);
				case "Livro" -> new Livro(nomeComExtensao, categoria, duracao, detalhes);
				default -> null;
				};

				if (m != null) {
					m.setCaminho(arquivoTpoo.getAbsolutePath());
					m.setTamanhoBytes(0);

					try (PrintWriter pw = new PrintWriter(arquivoTpoo)) {
						pw.println("Titulo,Tipo,Categoria,Detalhes,Duracao");
						pw.println(m.toCSV());
					}

					gerenciador.adicionar(m);
					gerenciador.salvarCSV();
					atualizarTabela();

					JOptionPane.showMessageDialog(this, "Mídia cadastrada com sucesso!\nArquivo salvo como: "
							+ arquivoTpoo.getName() + "\nRegistrado no sistema como: " + nomeComExtensao);
				}
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "Erro ao criar a mídia: " + ex.getMessage());
				ex.printStackTrace();
			}

		}
	}

	/**
	 * Formata a duração para exibição conforme o tipo de mídia.
	 * 
	 * Formatação por tipo: - Livro: adiciona " pág" (ex: "250 pág") - Filme/Música:
	 * mantém formato original (ex: "3:45")
	 * 
	 * Para valores vazios ou nulos: - Livro: retorna "0 pág" - Filme/Música:
	 * retorna "0 min e 00 seg"
	 * 
	 * @param duracao String com a duração a ser formatada
	 * @param tipo    Tipo da mídia ("Livro", "Filme" ou "Música")
	 * @return String formatada para exibição na tabela
	 */
	private String formatarDuracao(String duracao, String tipo) {
		if (duracao == null || duracao.isBlank())
			return tipo.equals("Livro") ? "0 pág" : "0 min e 00 seg";
		if (tipo.equals("Livro"))
			return duracao + " pág";
		return duracao;

	}

	/**
	 * Obtém a mídia atualmente selecionada na tabela.
	 * 
	 * Valida se há uma linha selecionada e busca a mídia correspondente pelo
	 * título. Exibe mensagem de erro se nenhuma mídia estiver selecionada.
	 * 
	 * @return Midia selecionada, ou null se nenhuma linha estiver selecionada
	 */
	private Midia selecionarMidiaNaLista() {
		int row = tabela.getSelectedRow();
		if (row == -1) {
			JOptionPane.showMessageDialog(this, "Selecione uma mídia na tabela.");
			return null;
		}
		String titulo = (String) tabela.getValueAt(row, 1);
		return gerenciador.buscarPorTitulo(titulo);

	}

	/**
	 * Adiciona uma mídia existente ao sistema.
	 * 
	 * Fluxo de execução: 1. Usuário seleciona o tipo de mídia (Filme/Música/Livro)
	 * 2. Seleciona arquivo existente no sistema com filtro de extensão apropriado
	 * 3. Informa categoria e detalhes (artista/idioma/autor) 4. Sistema utiliza o
	 * Gerenciador para extrair metadados (duração, páginas) 5. Cria arquivo .tpoo
	 * com metadados e adiciona ao sistema
	 * 
	 * Extensões suportadas: - Filmes: .mp4, .mkv, .avi - Músicas: .mp3 - Livros:
	 * .pdf, .epub
	 */
	private void adicionarMidia() {
		String[] opcoes = { "Filme", "Música", "Livro" };
		String tipo = (String) JOptionPane.showInputDialog(this, "Selecione o tipo:", "Tipo de Mídia",
				JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
		if (tipo == null)
			return;

		JFileChooser c = new JFileChooser();
		if (tipo.equals("Filme"))
			c.setFileFilter(new FileNameExtensionFilter("Vídeos", "mp4", "mkv", "avi"));
		if (tipo.equals("Música"))
			c.setFileFilter(new FileNameExtensionFilter("Áudios", "mp3"));
		if (tipo.equals("Livro"))
			c.setFileFilter(new FileNameExtensionFilter("Livros", "pdf", "epub"));

		if (c.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
			return;
		File arq = c.getSelectedFile();

		String cat = JOptionPane.showInputDialog(this, "Categoria:");
		if (cat == null || cat.isBlank())
			cat = "Desconhecida";

		String label = tipo.equals("Filme") ? "Idioma:" : tipo.equals("Música") ? "Artista:" : "Autor:";
		String det = JOptionPane.showInputDialog(this, label);
		if (det == null || det.isBlank())
			det = tipo.equals("Livro") ? Gerenciador.obterAutorPDF(arq) : "Desconhecido";

		String dur = Gerenciador.obterDuracaoArquivo(arq);
		Midia m = tipo.equals("Filme") ? new Filme(arq.getName(), cat, dur, det)
				: tipo.equals("Música") ? new Musica(arq.getName(), cat, dur, det)
						: new Livro(arq.getName(), cat, dur, det);

		m.setCaminho(arq.getAbsolutePath());
		try {
			m.setTamanhoBytes(Files.size(arq.toPath()));
		} catch (Exception e) {
		}
		gerenciador.adicionar(m);
		criarArquivoTpoo(m);
		gerenciador.salvarCSV();
		atualizarTabela();
		JOptionPane.showMessageDialog(this, "Mídia adicionada com sucesso!");
	}

	/**
	 * Cria arquivo .tpoo com metadados da mídia.
	 * 
	 * O arquivo .tpoo é criado no mesmo diretório do arquivo original (substituindo
	 * a extensão original) e contém os metadados da mídia em formato CSV para
	 * backup e referência.
	 * 
	 * Formato do arquivo: - Linha 1: Cabeçalho CSV
	 * (Titulo,Tipo,Categoria,Detalhes,Duracao) - Linha 2: Dados da mídia no formato
	 * CSV
	 * 
	 * Exemplo: "filme.mp4" gera "filme.tpoo"
	 * 
	 * @param m Mídia cujos metadados serão salvos no arquivo .tpoo
	 */
	private void criarArquivoTpoo(Midia m) {
		try {
			File original = new File(m.getCaminho());
			String base = original.getAbsolutePath().replaceFirst("\\.[^.]+$", "");
			File tpoo = new File(base + ".tpoo");

			try (PrintWriter pw = new PrintWriter(tpoo)) {
				pw.println("Titulo,Tipo,Categoria,Detalhes,Duracao");
				pw.println(m.toCSV());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/**
	 * Permite alterar apenas a categoria da mídia selecionada.
	 * 
	 * Abre um diálogo simples para edição da categoria, atualiza o CSV e o arquivo
	 * .tpoo, e recarrega a tabela.
	 */
	private void alterarCategoria() {
		Midia m = selecionarMidiaNaLista();
		if (m != null) {
			String novaCategoria = JOptionPane.showInputDialog(this, "Nova categoria:", m.getCategoria());
			if (novaCategoria != null && !novaCategoria.isBlank()) {
				m.setCategoria(novaCategoria);
				gerenciador.salvarCSV();
				criarArquivoTpoo(m);
				atualizarTabela();
			}
		}

	}

	/**
	 * Renomeia o arquivo físico da mídia selecionada.
	 * 
	 * Funcionalidades: - Valida caracteres inválidos no nome - Mantém a extensão
	 * original do arquivo - Renomeia o arquivo no sistema de arquivos - Atualiza
	 * todos os registros (tabela, CSV, .tpoo)
	 * 
	 * Caracteres proibidos: \ / : * ? " < > |
	 */
	private void alterarNome() {
		Midia m = selecionarMidiaNaLista();
		if (m == null)
			return;

		String nome = JOptionPane.showInputDialog(this, "Novo Nome (sem extensão):", stripExtension(m.getCaminho()));
		if (nome == null || nome.isBlank())
			return;
		if (!isValidFileName(nome)) {
			JOptionPane.showMessageDialog(this, "Nome inválido! Evite \\ / : * ? \" < > |");
			return;
		}

		File a = new File(m.getCaminho());
		String ext = a.getName().contains(".") ? a.getName().substring(a.getName().lastIndexOf('.')) : "";
		File n = new File(a.getParent(), nome + ext);

		if (Gerenciador.moverArquivo(a, n)) {
			m.setTitulo(nome + ext);
			m.setCaminho(n.getAbsolutePath());
			try {
				m.setTamanhoBytes(Files.size(n.toPath()));
			} catch (Exception e) {
			}
			criarArquivoTpoo(m);
			gerenciador.salvarCSV();
			atualizarTabela();
			JOptionPane.showMessageDialog(this, "Nome alterado com sucesso!");
		} else
			JOptionPane.showMessageDialog(this, "Falha ao renomear o arquivo.");

	}

	/**
	 * Remove a extensão de um nome de arquivo ou caminho completo.
	 * 
	 * Exemplos: - "filme.mp4" → "filme" - "/pasta/musica.mp3" → "musica" -
	 * "documento" → "documento" (sem extensão)
	 * 
	 * Útil para operações de renomeação onde o usuário deve fornecer apenas o nome
	 * base sem extensão.
	 * 
	 * @param caminhoOuNome Caminho completo ou nome do arquivo
	 * @return Nome do arquivo sem extensão, ou string vazia se null
	 */
	private String stripExtension(String caminhoOuNome) {
		if (caminhoOuNome == null)
			return "";
		String nome = new File(caminhoOuNome).getName();
		int i = nome.lastIndexOf('.');
		if (i > 0)
			return nome.substring(0, i);
		return nome;

	}

	/**
	 * Valida se um nome de arquivo contém apenas caracteres permitidos.
	 * 
	 * Verifica se o nome NÃO contém caracteres proibidos pelo sistema de arquivos
	 * Windows/Linux/macOS: \ / : * ? " < > |
	 * 
	 * @param nome Nome do arquivo a ser validado (sem caminho)
	 * @return true se o nome é válido, false se contém caracteres proibidos ou é
	 *         null
	 */
	private boolean isValidFileName(String nome) {
		return nome != null && !nome.matches(".*[\\\\/:*?\"<>|].*");

	}

	/**
	 * Remove uma mídia do sistema.
	 * 
	 * Oferece duas opções ao usuário: 1. Remover apenas da lista (arquivo permanece
	 * no disco) 2. Deletar arquivo (remove arquivo físico e arquivo .tpoo)
	 * 
	 * Solicita confirmação antes de executar a ação. Atualiza tabela e CSV após
	 * remoção bem-sucedida.
	 */
	private void removerMidia() {
		Midia m = selecionarMidiaNaLista();
		if (m == null)
			return;

		String[] opcoes = { "Remover da lista", "Deletar arquivo", "Cancelar" };
		int escolha = JOptionPane.showOptionDialog(this, "Remover \"" + m.getTitulo() + "\" de qual forma?", "Remoção",
				JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);

		if (escolha == 2 || escolha == JOptionPane.CLOSED_OPTION)
			return;

		boolean deletarArquivo = (escolha == 1);
		String msg = deletarArquivo ? "Deletar \"" + m.getTitulo() + "\" do computador?\nEssa ação é permanente!"
				: "Remover \"" + m.getTitulo() + "\" apenas da lista?";
		int confirmar = JOptionPane.showConfirmDialog(this, msg, "Confirmação", JOptionPane.YES_NO_OPTION);

		if (confirmar != JOptionPane.YES_OPTION)
			return;

		boolean deletado = false;
		if (deletarArquivo) {
			File arq = new File(m.getCaminho());
			if (arq.exists())
				deletado = arq.delete();
			File tpoo = new File(m.getCaminho().replaceFirst("\\.[^.]+$", "") + ".tpoo");
			if (tpoo.exists())
				tpoo.delete();
		}

		gerenciador.remover(m);
		gerenciador.salvarCSV();
		atualizarTabela();

		String msgFinal = deletarArquivo
				? (deletado ? "Arquivo e mídia removidos!" : "Mídia removida, arquivo não encontrado.")
				: "Mídia removida da lista!";
		JOptionPane.showMessageDialog(this, msgFinal);
	}

	/**
	 * Move o arquivo da mídia para outro diretório.
	 * 
	 * Fluxo de execução: 1. Usuário seleciona pasta de destino via JFileChooser 2.
	 * Sistema move arquivo físico para o novo local 3. Atualiza caminho da mídia no
	 * sistema 4. Recria arquivo .tpoo no novo local 5. Atualiza CSV e recarrega
	 * tabela
	 * 
	 * O nome original do arquivo é mantido, apenas o diretório muda.
	 */
	private void moverMidia() {
		Midia m = selecionarMidiaNaLista();
		if (m == null)
			return;

		JFileChooser chooser = new JFileChooser();
		chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
			File novaPasta = chooser.getSelectedFile();
			File original = new File(m.getCaminho());
			File destino = new File(novaPasta, original.getName());
			if (Gerenciador.moverArquivo(original, destino)) {
				m.setCaminho(destino.getAbsolutePath());
				try {
					m.setTamanhoBytes(Files.size(destino.toPath()));
				} catch (Exception ignored) {
				}
				gerenciador.salvarCSV();
				criarArquivoTpoo(m);
				JOptionPane.showMessageDialog(this, "Mídia movida com sucesso!");
				atualizarTabela();
			} else {
				JOptionPane.showMessageDialog(this, "Falha ao mover o arquivo.");
			}
		}

	}

	/**
	 * Exibe informações detalhadas da mídia selecionada em um diálogo.
	 * 
	 * Mostra: - Tipo da mídia (com emoji correspondente) - Título - Categoria -
	 * Detalhes específicos (artista/idioma/autor) - Duração ou número de páginas -
	 * Tamanho do arquivo formatado
	 * 
	 * O tamanho é obtido do sistema de arquivos em tempo real.
	 */
	private void exibirMidia() {
		Midia m = selecionarMidiaNaLista();
		if (m == null)
			return;

		long bytes = 0;
		try {
			File arq = new File(m.getCaminho());
			if (arq.exists())
				bytes = Files.size(arq.toPath());
		} catch (Exception ignored) {
		}

		String tam = formatarTamanho(bytes);
		JOptionPane.showMessageDialog(this, m.exibirDetalhes() + "\nTamanho: " + tam, "Informações da Mídia",
				JOptionPane.INFORMATION_MESSAGE);

	}

	/**
	 * Formata o tamanho de arquivo em bytes para formato legível.
	 * 
	 * Conversões automáticas: - Menos de 1024 bytes: exibe em bytes - 1024 bytes a
	 * 1 MB: exibe em KB - 1 MB a 1 GB: exibe em MB - 1 GB ou mais: exibe em GB
	 * 
	 * Exemplos: - 500 → "500.00 bytes" - 2048 → "2.00 KB" - 5242880 → "5.00 MB"
	 * 
	 * @param b Tamanho em bytes (deve ser não-negativo)
	 * @return String formatada com duas casas decimais e unidade apropriada, ou
	 *         "Arquivo não encontrado" se b <= 0
	 */
	private String formatarTamanho(long b) {
		if (b <= 0)
			return "Arquivo não encontrado";
		String[] un = { "bytes", "KB", "MB", "GB" };
		double v = b;
		int i = 0;
		while (v >= 1024 && i < un.length - 1) {
			v /= 1024;
			i++;
		}
		return String.format("%.2f %s", v, un[i]);

	}

	/**
	 * Método principal que inicia a aplicação.
	 * 
	 * Cria e exibe a tela principal na thread de eventos do Swing (EDT) para
	 * garantir thread-safety da interface gráfica.
	 * 
	 * @param args Argumentos de linha de comando (não utilizados)
	 */
	public static void main(String[] args) {
		new TelaPrincipal().setVisible(true);
	}
}