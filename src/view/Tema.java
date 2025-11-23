package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * @author Lucas Lino, Ryan Henrique, Marco Miguel Borba
 * Classe utilitária para gerenciar o tema visual da aplicação.
 * 
 * Centraliza cores, fontes e estilos visuais, facilitando manutenção
 * e consistência da interface gráfica.
 * 
 */
public class Tema {
    /** Cor de fundo escura principal */
    public static final Color BG_ESCURO = new Color(30, 30, 30);
    
    /** Cor de fundo média */
    public static final Color BG_MEDIO = new Color(45, 45, 45);
    
    /** Cor de fundo clara */
    public static final Color BG_CLARO = new Color(55, 55, 55);
    
    /** Cor de bordas */
    public static final Color BORDA = new Color(60, 60, 60);
    
    /** Cor do texto */
    public static final Color TEXTO = new Color(220, 220, 220);
    
    /** Cor de destaque/ações principais */
    public static final Color DESTAQUE = new Color(70, 130, 180);

    /** Fonte padrão do sistema */
    public static final Font FONTE_PADRAO = new Font("Monospace", Font.PLAIN, 11);
    
    /** Fonte em negrito */
    public static final Font FONTE_NEGRITO = new Font("Monospace", Font.BOLD, 11);

    /**
     * Aplica o tema escuro a todos os componentes Swing.
     * 
     * Configura o UIManager com as cores do tema escuro.
     */
    public static void aplicarTemaEscuro() {
        UIManager.put("OptionPane.background", BG_MEDIO);
		UIManager.put("Panel.background", BG_MEDIO);
		UIManager.put("OptionPane.messageForeground", TEXTO);
		UIManager.put("Button.background", BG_CLARO);
		UIManager.put("Button.foreground", TEXTO);
		UIManager.put("TextField.background", BG_CLARO);
		UIManager.put("TextField.foreground", TEXTO);
		UIManager.put("TextField.caretForeground", TEXTO);
		UIManager.put("ComboBox.background", BG_CLARO);
		UIManager.put("ComboBox.foreground", TEXTO);
		UIManager.put("Label.foreground", TEXTO);
		UIManager.put("RadioButton.background", BG_MEDIO);
		UIManager.put("RadioButton.foreground", TEXTO);
		UIManager.put("CheckBox.background", BG_MEDIO);
		UIManager.put("CheckBox.foreground", TEXTO);
    }

    /**
     * Cria um painel com fundo escuro padrão.
     * 
     * @return JPanel com tema aplicado
     */
    public static JPanel criarPainel() {
        JPanel p = new JPanel();
        p.setBackground(BG_MEDIO);
        return p;
    }

    /**
     * Cria um painel escuro com layout de grid para formulários.
     * 
     * @return JPanel formatado para diálogos
     */
    public static JPanel criarPainelEscuro() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBackground(BG_MEDIO);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        return panel;
    }

    /**
     * Cria um JLabel estilizado com o tema.
     * 
     * @param texto O texto do label
     * @return JLabel com tema aplicado
     */
    public static JLabel criarLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setForeground(TEXTO);
        return label;
    }

    /**
     * Cria um JTextField estilizado com o tema.
     * 
     * @return JTextField com tema aplicado
     */
    public static JTextField criarTextField() {
        JTextField tf = new JTextField();
        tf.setBackground(BG_CLARO);
        tf.setForeground(TEXTO);
        tf.setCaretColor(TEXTO);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA),
                new EmptyBorder(5, 5, 5, 5)
        ));
        return tf;
    }

    /**
     * Aplica estilo ao JComboBox.
     * 
     * @param combo O combo box a ser estilizado
     */
    public static void estilizarComboBox(JComboBox<?> combo) {
        combo.setBackground(BG_CLARO);
        combo.setForeground(TEXTO);
        combo.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70)));
        combo.setFont(FONTE_PADRAO);
    }

    /**
     * Cria um botão estilizado com cor de fundo personalizada.
     * 
     * @param texto    O texto do botão
     * @param corFundo A cor de fundo do botão
     * @return JButton estilizado
     */
    public static JButton criarBotao(String texto, Color corFundo) {
        JButton btn = new JButton(texto);
        btn.setBackground(corFundo);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONTE_NEGRITO);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(150, 40));
        return btn;
    }

    /**
     * Aplica estilo personalizado a uma JTable.
     * 
     * @param tabela A tabela a ser estilizada
     */
    public static void estilizarTabela(JTable tabela) {
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(25);
        tabela.setBackground(new Color(50, 50, 50));
        tabela.setForeground(TEXTO);
        tabela.setGridColor(BORDA);
        tabela.setSelectionBackground(DESTAQUE);
        tabela.setSelectionForeground(Color.WHITE);
        tabela.setFont(FONTE_PADRAO);

        JTableHeader cabecalho = tabela.getTableHeader();
        cabecalho.setBackground(new Color(35, 35, 35));
        cabecalho.setForeground(TEXTO);
        cabecalho.setFont(new Font("Monospace", Font.BOLD, 12));
    }
}