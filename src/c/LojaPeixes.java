package c;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatDarkLaf;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

public class LojaPeixes extends JFrame {
    static final Color INK = new Color(22, 47, 62), MUTED = new Color(110, 128, 141);
    static final Color TEAL = new Color(0, 127, 120), BG = new Color(243, 247, 249);
    static final Color LINE = new Color(228, 235, 239), AMBER = new Color(160, 100, 15);
    static final Locale BR = Locale.forLanguageTag("pt-BR");
    static boolean modoEscuro;

    public LojaPeixes() {
        super("Maré • Gestão da peixaria");
        setContentPane(new PainelLoja(true));
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                PainelLoja painel = (PainelLoja) getContentPane();
                if (painel.ocupado) {
                    JOptionPane.showMessageDialog(painel, "Aguarde a operação terminar antes de fechar.");
                } else if (painel.podeDescartar()) dispose();
            }
        });
        setMinimumSize(new Dimension(1120, 740));
        Dimension tela = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1440, tela.width - 60), Math.min(900, tela.height - 70));
        setLocationRelativeTo(null);
    }

    static void configurarTema() {
        configurarTema(false);
    }

    static void configurarTema(boolean escuro) {
        modoEscuro = escuro;
        if (escuro) FlatDarkLaf.setup(); else FlatLightLaf.setup();
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Component.focusColor", new Color(119, 197, 188));
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("TextField.margin", new Insets(10, 12, 10, 12));
        UIManager.put("Button.margin", new Insets(10, 15, 10, 15));
        UIManager.put("TableHeader.background", escuro ? new Color(32, 48, 60) : new Color(248, 250, 251));
        UIManager.put("TableHeader.foreground", corTexto(MUTED));
        UIManager.put("Table.background", corFundo(Color.WHITE));
        UIManager.put("Table.foreground", corTexto(INK));
        UIManager.put("Table.selectionBackground", corFundo(new Color(225, 244, 239)));
        UIManager.put("Table.selectionForeground", corTexto(INK));
    }

    // Mantém as cores próprias da marca em sintonia com o tema do FlatLaf.
    static Color corTexto(Color cor) {
        if (!modoEscuro) return cor;
        if (INK.equals(cor)) return new Color(226, 237, 243);
        if (MUTED.equals(cor)) return new Color(163, 183, 197);
        if (TEAL.equals(cor)) return new Color(103, 219, 190);
        if (AMBER.equals(cor)) return new Color(246, 199, 103);
        if (new Color(61, 106, 177).equals(cor)) return new Color(140, 183, 247);
        if (new Color(176, 59, 65).equals(cor) || new Color(178, 62, 69).equals(cor)
                || new Color(184, 58, 66).equals(cor)) return new Color(255, 157, 164);
        return cor;
    }

    static Color corFundo(Color cor) {
        if (!modoEscuro) return cor;
        if (BG.equals(cor)) return new Color(15, 25, 35);
        if (Color.WHITE.equals(cor)) return new Color(24, 37, 49);
        if (LINE.equals(cor)) return new Color(50, 68, 81);
        if (new Color(250, 252, 253).equals(cor)) return new Color(28, 42, 54);
        if (new Color(225, 244, 239).equals(cor)) return new Color(35, 75, 75);
        if (new Color(238, 248, 246).equals(cor)) return new Color(29, 58, 62);
        if (new Color(226, 245, 236).equals(cor)) return new Color(31, 73, 62);
        if (new Color(252, 233, 234).equals(cor)) return new Color(78, 40, 47);
        if (new Color(255, 244, 217).equals(cor)) return new Color(76, 61, 35);
        return cor;
    }

    static void definirCor(JComponent componente, Color cor) {
        componente.putClientProperty("mare.foreground", cor);
        componente.setForeground(corTexto(cor));
    }

    static void aplicarCores(Component componente) {
        if (componente instanceof JTable tabela) {
            tabela.setBackground(UIManager.getColor("Table.background"));
            tabela.setForeground(UIManager.getColor("Table.foreground"));
            tabela.setSelectionBackground(UIManager.getColor("Table.selectionBackground"));
            tabela.setSelectionForeground(UIManager.getColor("Table.selectionForeground"));
        }
        if (componente instanceof JTableHeader cabecalho) {
            cabecalho.setBackground(UIManager.getColor("TableHeader.background"));
            cabecalho.setForeground(UIManager.getColor("TableHeader.foreground"));
        }
        if (componente instanceof JComponent c) {
            if (c.getClientProperty("mare.foreground") instanceof Color cor) c.setForeground(corTexto(cor));
            if (c.getClientProperty("mare.background") instanceof Color cor) c.setBackground(corFundo(cor));
            if (Boolean.TRUE.equals(c.getClientProperty("mare.border")))
                c.setBorder(BorderFactory.createLineBorder(corFundo(LINE)));
        }
        if (componente instanceof Container container)
            for (Component filho : container.getComponents()) aplicarCores(filho);
    }

    static BigDecimal lerPreco(String texto) {
        String valor = texto.strip();
        if (!valor.matches("\\d+(?:[.,]\\d{1,2})?"))
            throw new IllegalArgumentException("Use um preço como 25,90, sem separador de milhar.");
        BigDecimal numero = new BigDecimal(valor.replace(',', '.')).setScale(2);
        if (numero.compareTo(new BigDecimal("99999999.99")) > 0)
            throw new IllegalArgumentException("O preço máximo é R$ 99.999.999,99.");
        return numero;
    }

    static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").toLowerCase(BR);
    }

    static String situacao(int estoque) {
        return estoque == 0 ? "Esgotado" : estoque <= 10 ? "Estoque baixo" : "Disponível";
    }

    static class PainelLoja extends JPanel {
        final PeixeDAO dao = new PeixeDAO();
        final ModeloPeixes modelo = new ModeloPeixes();
        final JTable tabela = new JTable(modelo);
        final TableRowSorter<ModeloPeixes> sorter = new TableRowSorter<>(modelo);
        final JTextField busca = new JTextField();
        final JComboBox<String> filtro = new JComboBox<>(new String[]{"Todos os produtos", "Disponíveis", "Estoque baixo", "Esgotados"});
        final JTextField especie = new JTextField(), preco = new JTextField();
        final JSpinner estoque = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
        final JLabel total = label("—", 29, true, INK), unidades = label("—", 29, true, INK);
        final JLabel valor = label("—", 27, true, INK), alertas = label("—", 29, true, INK);
        final JLabel quantidade = label("Carregando produtos", 12, false, MUTED);
        final JLabel conexao = label("●  Conectando", 12, true, MUTED);
        final JLabel status = label("Buscando seu catálogo...", 12, false, MUTED);
        final JLabel sincronizacao = label("Ainda não atualizado", 11, false, MUTED);
        final JLabel formTitulo = label("Cadastrar produto", 20, true, INK);
        final JLabel formSub = label("Adicione um peixe ao seu catálogo.", 12, false, MUTED);
        final JLabel previewNome = label("Seu próximo produto", 16, true, INK);
        final JLabel previewValor = label("R$ 0,00 / un.", 14, true, TEAL);
        final JLabel previewEstoque = label("0 unidades em estoque", 11, false, MUTED);
        final JLabel feedback = label(" ", 11, false, new Color(184, 58, 66));
        final JButton salvar = primary("Cadastrar produto"), novo = new JButton("Limpar campos");
        final JButton excluir = new JButton("Excluir produto"), atualizar = new JButton("Atualizar");
        final JButton adicionar = primary("+  Novo produto"), exportar = new JButton("Exportar CSV");
        final JButton alternarTema = new JButton();
        final List<JButton> navegacao = new ArrayList<>();
        final CardLayout listaLayout = new CardLayout();
        final JPanel listaCards = new JPanel(listaLayout);
        JPanel faixaDestaque;
        JPanel previewProduto;
        Integer idSelecionado;
        boolean ocupado, preenchendo, alterado;
        int linhaAnterior = -1;
        final NumberFormat moeda = NumberFormat.getCurrencyInstance(BR);

        PainelLoja(boolean conectar) {
            super(new BorderLayout());
            putClientProperty("mare.background", BG);
            setBackground(corFundo(BG));
            add(sidebar(), BorderLayout.WEST);
            JPanel principal = transparent(new BorderLayout(0, 18));
            principal.setBorder(new EmptyBorder(24, 28, 16, 28));
            JPanel topo = transparent(new BorderLayout(0, 18));
            topo.add(cabecalho(), BorderLayout.NORTH);
            faixaDestaque = hero();
            topo.add(faixaDestaque, BorderLayout.CENTER);
            topo.add(indicadores(), BorderLayout.SOUTH);
            principal.add(topo, BorderLayout.NORTH);
            JPanel trabalho = transparent(new BorderLayout(18, 0));
            trabalho.add(catalogo(), BorderLayout.CENTER);
            trabalho.add(formulario(), BorderLayout.EAST);
            principal.add(trabalho, BorderLayout.CENTER);
            JPanel rodape = transparent(new BorderLayout());
            rodape.add(status, BorderLayout.CENTER);
            rodape.add(sincronizacao, BorderLayout.EAST);
            principal.add(rodape, BorderLayout.SOUTH);
            add(principal, BorderLayout.CENTER);
            addComponentListener(new ComponentAdapter() {
                public void componentResized(ComponentEvent e) { ajustarTamanho(); }
            });
            eventos();
            atualizarBotaoTema();
            aplicarCores(this);
            if (conectar) executar(null, "Catálogo atualizado.");
            else { conexao.setText("●  Prévia do catálogo"); ocupado(false); }
        }

        void ajustarTamanho() {
            boolean mostrar = getHeight() >= 800 && getWidth() >= 1250;
            if (faixaDestaque.isVisible() != mostrar) {
                faixaDestaque.setVisible(mostrar);
                revalidate();
            }
            if (previewProduto != null && previewProduto.isVisible() != (getHeight() >= 820)) {
                previewProduto.setVisible(getHeight() >= 820);
                revalidate();
            }
        }

        JPanel sidebar() {
            JPanel side = new JPanel(new BorderLayout());
            side.setBackground(INK);
            side.setPreferredSize(new Dimension(186, 0));
            side.setBorder(new EmptyBorder(32, 18, 24, 18));
            JPanel cima = transparent(new BorderLayout(0, 38));
            JPanel marca = transparent(new BorderLayout(10, 0));
            marca.add(new JLabel(new FishIcon(36, new Color(98, 219, 191))), BorderLayout.WEST);
            JPanel nome = vertical();
            nome.add(label("maré", 30, true, Color.WHITE));
            nome.add(label("PEIXARIA & GESTÃO", 9, true, new Color(142, 173, 185)));
            marca.add(nome, BorderLayout.CENTER);
            cima.add(marca, BorderLayout.NORTH);
            JPanel menu = vertical();
            menu.add(label("ESPAÇO DA LOJA", 10, true, new Color(135, 165, 180)));
            menu.add(Box.createVerticalStrut(16));
            String[] nomes = {"Catálogo", "Disponíveis", "Reposição", "Esgotados"};
            for (int i = 0; i < nomes.length; i++) {
                int opcao = i;
                JButton botao = new JButton(nomes[i]);
                botao.setHorizontalAlignment(SwingConstants.LEFT);
                botao.setMaximumSize(new Dimension(160, 43));
                botao.setAlignmentX(LEFT_ALIGNMENT);
                botao.setBorder(new EmptyBorder(12, 14, 12, 8));
                botao.setOpaque(true);
                botao.setBorderPainted(false);
                botao.addActionListener(e -> filtro.setSelectedIndex(opcao));
                navegacao.add(botao);
                menu.add(botao);
                menu.add(Box.createVerticalStrut(7));
            }
            menu.add(Box.createVerticalStrut(28));
            menu.add(label("Seu estoque,", 13, false, new Color(172, 195, 204)));
            menu.add(label("sempre à mão.", 13, false, new Color(172, 195, 204)));
            cima.add(menu, BorderLayout.CENTER);
            side.add(cima, BorderLayout.NORTH);
            JPanel base = vertical();
            alternarTema.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            alternarTema.setAlignmentX(LEFT_ALIGNMENT);
            alternarTema.setBackground(new Color(36, 78, 88));
            alternarTema.setForeground(new Color(210, 238, 232));
            base.add(alternarTema);
            base.add(Box.createVerticalStrut(18));
            base.add(label("MARÉ / PAINEL DA LOJA", 9, true, new Color(135, 165, 180)));
            base.add(Box.createVerticalStrut(8));
            base.add(label("Feito para o seu dia a dia", 11, false, new Color(182, 202, 211)));
            side.add(base, BorderLayout.SOUTH);
            destacarNav();
            return side;
        }

        JPanel cabecalho() {
            JPanel p = transparent(new BorderLayout());
            JPanel textos = vertical();
            textos.add(label("LOJA  /  VISÃO GERAL", 10, true, MUTED));
            textos.add(Box.createVerticalStrut(5));
            textos.add(label("Catálogo de produtos", 26, true, INK));
            p.add(textos, BorderLayout.CENTER);
            JPanel acoes = transparent(new FlowLayout(FlowLayout.RIGHT, 10, 8));
            acoes.add(conexao);
            acoes.add(adicionar);
            p.add(acoes, BorderLayout.EAST);
            return p;
        }

        JPanel hero() {
            Rounded p = new Rounded(new Color(10, 107, 104), new Color(17, 72, 82));
            p.setLayout(new BorderLayout(20, 0));
            p.setBorder(new EmptyBorder(18, 22, 18, 22));
            JPanel textos = vertical();
            textos.add(label("ORGANIZAÇÃO QUE RENDE", 10, true, new Color(163, 233, 216)));
            textos.add(Box.createVerticalStrut(5));
            textos.add(label("Tudo pronto para uma boa maré.", 22, true, Color.WHITE));
            textos.add(Box.createVerticalStrut(5));
            textos.add(label("Produtos, preços e estoque em um só lugar.", 12, false, new Color(209, 235, 233)));
            p.add(textos, BorderLayout.CENTER);
            JPanel selo = transparent(new BorderLayout(14, 0));
            selo.add(new JLabel(new FishIcon(68, new Color(160, 225, 211))), BorderLayout.WEST);
            JPanel info = vertical();
            info.add(label("CONTROLE DE ESTOQUE", 10, true, new Color(170, 220, 211)));
            info.add(Box.createVerticalStrut(7));
            info.add(label("Simples. Claro. Seu.", 14, true, Color.WHITE));
            selo.add(info, BorderLayout.CENTER);
            p.add(selo, BorderLayout.EAST);
            return p;
        }

        JPanel indicadores() {
            JPanel p = transparent(new GridLayout(1, 4, 12, 0));
            p.add(indicador("PRODUTOS", total, "Espécies no catálogo", "01", TEAL));
            p.add(indicador("EM ESTOQUE", unidades, "Unidades disponíveis", "02", new Color(61, 106, 177)));
            p.add(indicador("VALOR DO ESTOQUE", valor, "Preço × quantidade", "03", TEAL));
            p.add(indicador("PRECISAM DE ATENÇÃO", alertas, "Produtos com até 10 un.", "04", AMBER));
            return p;
        }

        JPanel indicador(String titulo, JLabel numero, String descricao, String indice, Color destaque) {
            Rounded p = card();
            p.setLayout(new BorderLayout(0, 10));
            JPanel linha = transparent(new BorderLayout());
            linha.add(label(titulo, 9, true, MUTED), BorderLayout.CENTER);
            linha.add(label(indice, 10, true, destaque), BorderLayout.EAST);
            p.add(linha, BorderLayout.NORTH);
            p.add(numero, BorderLayout.CENTER);
            p.add(label(descricao, 10, false, MUTED), BorderLayout.SOUTH);
            return p;
        }

        JPanel catalogo() {
            Rounded p = card();
            p.setLayout(new BorderLayout(0, 14));
            JPanel topo = vertical();
            JPanel linha = transparent(new BorderLayout());
            linha.add(label("Seus produtos", 18, true, INK), BorderLayout.WEST);
            exportar.setFont(font(11, true));
            linha.add(exportar, BorderLayout.EAST);
            topo.add(linha);
            topo.add(Box.createVerticalStrut(4));
            topo.add(label("Selecione um produto para consultar ou editar.", 11, false, MUTED));
            topo.add(Box.createVerticalStrut(16));
            JPanel pesquisa = transparent(new BorderLayout(10, 0));
            busca.putClientProperty("JTextField.placeholderText", "Buscar espécie ou código...");
            busca.putClientProperty("JTextField.leadingIcon", new SearchIcon());
            busca.setToolTipText("Buscar produtos (Ctrl+F)");
            pesquisa.add(busca, BorderLayout.CENTER);
            filtro.setPreferredSize(new Dimension(156, 38));
            pesquisa.add(filtro, BorderLayout.EAST);
            topo.add(pesquisa);
            p.add(topo, BorderLayout.NORTH);
            configurarTabela();
            JScrollPane scroll = new JScrollPane(tabela);
            scroll.setColumnHeaderView(tabela.getTableHeader());
            scroll.putClientProperty("mare.border", true);
            scroll.setBorder(BorderFactory.createLineBorder(corFundo(LINE)));
            scroll.getViewport().putClientProperty("mare.background", Color.WHITE);
            scroll.getViewport().setBackground(corFundo(Color.WHITE));
            listaCards.setOpaque(false);
            listaCards.add(scroll, "tabela");
            JPanel vazio = transparent(new GridBagLayout());
            JLabel texto = label("Nenhum produto encontrado. Ajuste a busca ou cadastre um novo.", 12, false, MUTED);
            vazio.add(texto);
            listaCards.add(vazio, "vazio");
            p.add(listaCards, BorderLayout.CENTER);
            JPanel fim = transparent(new BorderLayout());
            fim.add(quantidade, BorderLayout.CENTER);
            atualizar.setFont(font(11, true));
            fim.add(atualizar, BorderLayout.EAST);
            p.add(fim, BorderLayout.SOUTH);
            return p;
        }

        void configurarTabela() {
            tabela.setRowSorter(sorter);
            tabela.setRowHeight(54);
            tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            tabela.setFillsViewportHeight(true);
            tabela.setShowGrid(false);
            tabela.setIntercellSpacing(new Dimension(0, 0));
            tabela.getTableHeader().setReorderingAllowed(false);
            tabela.getTableHeader().setFont(font(10, true));
            tabela.getTableHeader().setPreferredSize(new Dimension(0, 37));
            int[] larguras = {52, 185, 100, 85, 125};
            for (int i = 0; i < larguras.length; i++) {
                tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
                tabela.getColumnModel().getColumn(i).setMinWidth(i == 1 ? 125 : 50);
                tabela.getColumnModel().getColumn(i).setCellRenderer(new ProdutoRenderer(i));
            }
            tabela.getColumnModel().getColumn(4).setMinWidth(114);
            tabela.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        }

        JPanel formulario() {
            Rounded p = card();
            p.setLayout(new BorderLayout());
            p.setPreferredSize(new Dimension(286, 0));
            JPanel conteudo = vertical();
            conteudo.add(formTitulo);
            conteudo.add(Box.createVerticalStrut(5));
            conteudo.add(formSub);
            conteudo.add(Box.createVerticalStrut(10));
            Rounded preview = new Rounded(new Color(238, 248, 246), null);
            previewProduto = preview;
            preview.setLayout(new BorderLayout(12, 0));
            preview.setBorder(new EmptyBorder(7, 10, 7, 10));
            preview.add(new JLabel(new FishIcon(38, TEAL)), BorderLayout.WEST);
            JPanel dados = vertical();
            dados.add(previewNome);
            dados.add(Box.createVerticalStrut(2));
            dados.add(previewValor);
            dados.add(Box.createVerticalStrut(2));
            dados.add(previewEstoque);
            preview.add(dados, BorderLayout.CENTER);
            conteudo.add(preview);
            conteudo.add(Box.createVerticalStrut(10));
            campo(conteudo, "Nome da espécie", especie);
            especie.putClientProperty("JTextField.placeholderText", "Ex.: Tilápia");
            preco.putClientProperty("JTextField.placeholderText", "0,00");
            preco.putClientProperty("JTextField.leadingComponent", label(" R$ ", 12, true, MUTED));
            JPanel duplo = transparent(new GridLayout(1, 2, 12, 0));
            JPanel esquerda = vertical(), direita = vertical();
            campo(esquerda, "Preço por unidade", preco);
            campo(direita, "Estoque (un.)", estoque);
            duplo.add(esquerda);
            duplo.add(direita);
            conteudo.add(duplo);
            JPanel acoes = vertical();
            acoes.setBorder(new EmptyBorder(8, 0, 0, 0));
            acoes.add(feedback);
            feedback.setVisible(false);
            acoes.add(Box.createVerticalStrut(6));
            salvar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            acoes.add(salvar);
            acoes.add(Box.createVerticalStrut(8));
            novo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            novo.setAlignmentX(LEFT_ALIGNMENT);
            acoes.add(novo);
            acoes.add(Box.createVerticalStrut(6));
            definirCor(excluir, new Color(176, 59, 65));
            excluir.setAlignmentX(LEFT_ALIGNMENT);
            excluir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
            acoes.add(excluir);
            acoes.add(Box.createVerticalStrut(8));
            acoes.add(label("Ctrl+N Novo   ·   Ctrl+S Salvar   ·   F5 Atualizar", 9, false, MUTED));
            JScrollPane scroll = new JScrollPane(conteudo);
            scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            p.add(scroll, BorderLayout.CENTER);
            p.add(acoes, BorderLayout.SOUTH);
            return p;
        }

        void eventos() {
            alternarTema.addActionListener(e -> alternarTema());
            atualizar.addActionListener(e -> { if (podeDescartar()) executar(null, "Catálogo atualizado."); });
            novo.addActionListener(e -> novoProduto());
            adicionar.addActionListener(e -> novoProduto());
            salvar.addActionListener(e -> salvar());
            excluir.addActionListener(e -> excluir());
            exportar.addActionListener(e -> exportar());
            filtro.addActionListener(e -> { destacarNav(); filtrar(); });
            busca.getDocument().addDocumentListener(change(this::filtrar));
            DocumentListener edicao = change(() -> { if (!preenchendo) alterado = true; preview(); });
            especie.getDocument().addDocumentListener(edicao);
            preco.getDocument().addDocumentListener(edicao);
            estoque.addChangeListener(e -> { if (!preenchendo) alterado = true; preview(); });
            tabela.getSelectionModel().addListSelectionListener(e -> {
                if (e.getValueIsAdjusting() || ocupado || preenchendo) return;
                int linha = tabela.getSelectedRow();
                if (linha < 0) { limpar(); return; }
                if (!podeDescartar()) {
                    preenchendo = true;
                    if (linhaAnterior >= 0 && linhaAnterior < tabela.getRowCount())
                        tabela.setRowSelectionInterval(linhaAnterior, linhaAnterior);
                    else tabela.clearSelection();
                    preenchendo = false;
                    return;
                }
                preencher(modelo.peixes.get(tabela.convertRowIndexToModel(linha)));
                linhaAnterior = linha;
            });
            atalho("control N", "novo", this::novoProduto);
            atalho("control S", "salvar", () -> { if (!ocupado) salvar(); });
            atalho("control F", "buscar", () -> { busca.requestFocusInWindow(); busca.selectAll(); });
            atalho("F5", "atualizar", () -> atualizar.doClick());
        }

        void atualizarBotaoTema() {
            String acao = modoEscuro ? "Modo claro" : "Modo escuro";
            alternarTema.setText(acao);
            alternarTema.setIcon(new ThemeIcon(modoEscuro));
            alternarTema.setToolTipText("Ativar " + acao.toLowerCase(BR));
            alternarTema.getAccessibleContext().setAccessibleName("Ativar " + acao.toLowerCase(BR));
        }

        void alternarTema() {
            // Atualiza os mesmos componentes, preservando dados, filtros e edição em andamento.
            boolean estavaPreenchendo = preenchendo;
            preenchendo = true;
            try {
                configurarTema(!modoEscuro);
                SwingUtilities.updateComponentTreeUI(this);
                aplicarCores(this);
                destacarNav();
                atualizarBotaoTema();
                revalidate();
                repaint();
            } finally {
                preenchendo = estavaPreenchendo;
            }
        }

        void atalho(String tecla, String nome, Runnable acao) {
            getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(tecla), nome);
            getActionMap().put(nome, new AbstractAction() { public void actionPerformed(ActionEvent e) { acao.run(); } });
        }

        boolean podeDescartar() {
            return !alterado || JOptionPane.showConfirmDialog(this, "Há alterações não salvas. Deseja descartá-las?",
                "Alterações pendentes", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
        }

        void novoProduto() {
            if (!ocupado && podeDescartar()) { limpar(); especie.requestFocusInWindow(); }
        }

        void preencher(Peixe peixe) {
            preenchendo = true;
            idSelecionado = peixe.getId();
            especie.setText(peixe.getEspecie());
            preco.setText(String.format(BR, "%.2f", peixe.getPreco()));
            estoque.setValue(peixe.getEstoque());
            formTitulo.setText("Editar produto");
            formSub.setText("Código #" + String.format("%03d", peixe.getId()) + " · Alterações salvas ao confirmar.");
            salvar.setText("Salvar alterações");
            novo.setText("Cancelar edição");
            excluir.setEnabled(true);
            feedback.setText(" "); feedback.setVisible(false);
            alterado = false;
            preenchendo = false;
            preview();
        }

        void limpar() {
            preenchendo = true;
            idSelecionado = null;
            linhaAnterior = -1;
            tabela.clearSelection();
            especie.setText(""); preco.setText(""); estoque.setValue(0);
            formTitulo.setText("Cadastrar produto");
            formSub.setText("Adicione um peixe ao seu catálogo.");
            salvar.setText("Cadastrar produto"); novo.setText("Limpar campos");
            excluir.setEnabled(false); feedback.setText(" "); feedback.setVisible(false);
            alterado = false; preenchendo = false;
            preview();
        }

        void preview() {
            String nome = especie.getText().strip();
            previewNome.setText(nome.isEmpty() ? "Seu próximo produto" : nome);
            previewNome.setToolTipText(nome);
            try { previewValor.setText(moeda.format(lerPreco(preco.getText())) + " / un."); }
            catch (IllegalArgumentException e) { previewValor.setText("R$ 0,00 / un."); }
            previewEstoque.setText(estoque.getValue() + " unidades em estoque");
        }

        void destacarNav() {
            for (int i = 0; i < navegacao.size(); i++) {
                JButton botao = navegacao.get(i);
                botao.setBackground(i == filtro.getSelectedIndex() ? new Color(36, 78, 88) : INK);
                botao.setForeground(i == filtro.getSelectedIndex() ? new Color(151, 237, 209) : new Color(190, 210, 220));
            }
        }

        void filtrar() {
            // Preserve o formulário quando a seleção desaparece por causa de uma busca.
            preenchendo = true;
            String texto = normalizar(busca.getText().strip());
            int opcao = filtro.getSelectedIndex();
            sorter.setRowFilter(new RowFilter<ModeloPeixes, Integer>() {
                public boolean include(Entry<? extends ModeloPeixes, ? extends Integer> e) {
                    Peixe peixe = modelo.peixes.get(e.getIdentifier());
                    boolean corresponde = normalizar(peixe.getEspecie()).contains(texto)
                        || Integer.toString(peixe.getId()).contains(texto);
                    return corresponde && switch (opcao) {
                        case 1 -> peixe.getEstoque() > 0;
                        case 2 -> peixe.getEstoque() <= 10;
                        case 3 -> peixe.getEstoque() == 0;
                        default -> true;
                    };
                }
            });
            linhaAnterior = tabela.getSelectedRow();
            preenchendo = false;
            quantidade.setText(tabela.getRowCount() + " de " + modelo.getRowCount() + " produtos · preços por unidade");
            listaLayout.show(listaCards, tabela.getRowCount() == 0 ? "vazio" : "tabela");
        }

        void salvar() {
            try {
                String nome = especie.getText().strip();
                if (nome.isEmpty() || nome.codePointCount(0, nome.length()) > 100) {
                    especie.requestFocusInWindow();
                    throw new IllegalArgumentException("Informe uma espécie com até 100 caracteres.");
                }
                BigDecimal numero;
                try { numero = lerPreco(preco.getText()); }
                catch (IllegalArgumentException e) { preco.requestFocusInWindow(); throw e; }
                estoque.commitEdit();
                Peixe peixe = new Peixe(nome, numero.doubleValue(), (Integer) estoque.getValue());
                Integer id = idSelecionado;
                if (id != null) peixe.setId(id);
                executar(() -> { if (id == null) dao.inserir(peixe); else dao.atualizar(peixe); },
                    id == null ? "Produto cadastrado com sucesso." : "Produto atualizado com sucesso.");
            } catch (IllegalArgumentException | java.text.ParseException e) {
                feedback.setText("Confira os campos destacados.");
                feedback.setVisible(true);
                JOptionPane.showMessageDialog(this, e.getMessage(), "Confira o produto", JOptionPane.WARNING_MESSAGE);
            }
        }

        void excluir() {
            if (idSelecionado == null || ocupado) return;
            Peixe peixe = modelo.peixes.stream().filter(p -> p.getId() == idSelecionado).findFirst().orElse(null);
            if (peixe == null) return;
            if (JOptionPane.showConfirmDialog(this, "Excluir \"" + peixe.getEspecie() + "\"?\nEssa ação remove o produto do catálogo.",
                    "Excluir produto", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                int id = idSelecionado;
                executar(() -> dao.excluir(id), "Produto excluído do catálogo.");
            }
        }

        void receber(List<Peixe> peixes) {
            limpar();
            modelo.peixes = new ArrayList<>(peixes);
            modelo.fireTableDataChanged();
            long quantidade = 0;
            int atencao = 0;
            BigDecimal soma = BigDecimal.ZERO;
            for (Peixe peixe : peixes) {
                quantidade += peixe.getEstoque();
                if (peixe.getEstoque() <= 10) atencao++;
                soma = soma.add(BigDecimal.valueOf(peixe.getPreco()).multiply(BigDecimal.valueOf(peixe.getEstoque())));
            }
            total.setText(Integer.toString(peixes.size())); unidades.setText(Long.toString(quantidade));
            valor.setText(moeda.format(soma)); alertas.setText(Integer.toString(atencao));
            definirCor(alertas, atencao > 0 ? AMBER : TEAL);
            filtrar();
        }

        @FunctionalInterface interface Operacao { void executar() throws Exception; }

        void executar(Operacao acao, String mensagem) {
            if (ocupado) return;
            ocupado(true);
            definirCor(status, MUTED);
            status.setText(acao == null ? "Atualizando catálogo..." : "Salvando alterações...");
            new SwingWorker<List<Peixe>, Void>() {
                boolean gravou;
                protected List<Peixe> doInBackground() throws Exception {
                    if (acao != null) { acao.executar(); gravou = true; }
                    return dao.listar();
                }
                protected void done() {
                    try {
                        receber(get());
                        conexao.setText("●  Conectado"); definirCor(conexao, TEAL);
                        status.setText(mensagem); definirCor(status, TEAL);
                        sincronizacao.setText("Atualizado às " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt(); status.setText("Atualização interrompida.");
                    } catch (ExecutionException e) {
                        if (gravou) { alterado = false; limpar(); }
                        conexao.setText("●  Sem conexão"); definirCor(conexao, new Color(176, 59, 65));
                        status.setText("Não foi possível atualizar. Confira o MySQL e tente novamente.");
                        JOptionPane.showMessageDialog(PainelLoja.this,
                            (gravou ? "O produto foi salvo, mas a lista não pôde ser atualizada.\n" : "Não foi possível concluir a operação.\n")
                            + "Verifique o MySQL no XAMPP.\n\n" + e.getCause().getMessage(),
                            "Conexão com a loja", JOptionPane.ERROR_MESSAGE);
                    } finally { ocupado(false); }
                }
            }.execute();
        }

        void ocupado(boolean valor) {
            ocupado = valor;
            for (JComponent c : new JComponent[]{tabela, busca, filtro, especie, preco, estoque, salvar, novo,
                    adicionar, exportar, atualizar}) c.setEnabled(!valor);
            for (JButton b : navegacao) b.setEnabled(!valor);
            excluir.setEnabled(!valor && idSelecionado != null);
        }

        void exportar() {
            JFileChooser seletor = new JFileChooser();
            seletor.setDialogTitle("Exportar produtos exibidos");
            seletor.setSelectedFile(new java.io.File("catalogo-peixaria.csv"));
            if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            java.nio.file.Path destino = seletor.getSelectedFile().toPath();
            if (java.nio.file.Files.exists(destino) && JOptionPane.showConfirmDialog(this, "Substituir o arquivo existente?",
                    "Arquivo existente", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            List<Peixe> visiveis = new ArrayList<>();
            for (int i = 0; i < tabela.getRowCount(); i++) visiveis.add(modelo.peixes.get(tabela.convertRowIndexToModel(i)));
            try {
                java.nio.file.Files.writeString(destino, csv(visiveis), java.nio.charset.StandardCharsets.UTF_8);
                status.setText("Catálogo exportado: " + visiveis.size() + " produtos.");
            } catch (java.io.IOException e) {
                JOptionPane.showMessageDialog(this, "Não foi possível salvar o arquivo.\n" + e.getMessage(), "Exportar catálogo", JOptionPane.ERROR_MESSAGE);
            }
        }

        class ProdutoRenderer extends DefaultTableCellRenderer {
            final int coluna;
            ProdutoRenderer(int coluna) { this.coluna = coluna; }
            public Component getTableCellRendererComponent(JTable t, Object v, boolean selecionado, boolean foco, int linha, int c) {
                super.getTableCellRendererComponent(t, v, selecionado, foco, linha, c);
                setBorder(new EmptyBorder(4, 10, 4, 10));
                setFont(font(12, coluna == 1 || coluna == 2));
                setForeground(corTexto(coluna == 0 ? MUTED : INK));
                setBackground(corFundo(selecionado ? new Color(225, 244, 239) : linha % 2 == 0 ? Color.WHITE : new Color(250, 252, 253)));
                setIcon(null);
                setHorizontalAlignment(coluna == 2 || coluna == 3 ? RIGHT : LEFT);
                if (coluna == 0) setText(String.format("%03d", v));
                if (coluna == 1) { setIcon(new FishIcon(27, TEAL)); setIconTextGap(10); }
                if (coluna == 2) setText(moeda.format(v));
                if (coluna == 3) setText(v + " un.");
                if (coluna == 4) {
                    Color fundo = "Disponível".equals(v) ? new Color(226, 245, 236) : "Esgotado".equals(v) ? new Color(252, 233, 234) : new Color(255, 244, 217);
                    Color cor = "Disponível".equals(v) ? TEAL : "Esgotado".equals(v) ? new Color(178, 62, 69) : AMBER;
                    JLabel badge = new JLabel(v.toString(), SwingConstants.CENTER) {
                        protected void paintComponent(Graphics g) {
                            Graphics2D p = (Graphics2D) g.create();
                            p.setColor(getBackground()); p.fillRect(0,0,getWidth(),getHeight());
                            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            int w = Math.min(getWidth()-8, getFontMetrics(getFont()).stringWidth(getText())+18);
                            p.setColor(corFundo(fundo)); p.fillRoundRect((getWidth()-w)/2,(getHeight()-26)/2,w,26,18,18);
                            p.dispose(); super.paintComponent(g);
                        }
                    };
                    badge.setFont(font(10, true)); badge.setForeground(corTexto(cor)); badge.setBackground(getBackground());
                    return badge;
                }
                return this;
            }
        }
    }

    static String csv(List<Peixe> peixes) {
        StringBuilder texto = new StringBuilder("\uFEFFCódigo;Espécie;Preço (R$);Estoque;Situação\r\n");
        for (Peixe peixe : peixes) {
            // Evita que nomes de espécies sejam interpretados como fórmulas ao abrir em planilhas.
            String nome = peixe.getEspecie();
            if (nome.stripLeading().matches("^[=+@-].*")) nome = "'" + nome;
            texto.append(peixe.getId()).append(';').append('"').append(nome.replace("\"", "\"\"")).append("\";")
                .append(String.format(BR, "%.2f", peixe.getPreco())).append(';').append(peixe.getEstoque()).append(';')
                .append(situacao(peixe.getEstoque())).append("\r\n");
        }
        return texto.toString();
    }

    static class ModeloPeixes extends AbstractTableModel {
        List<Peixe> peixes = new ArrayList<>();
        final String[] colunas = {"CÓD.", "PRODUTO", "PREÇO / UN.", "ESTOQUE", "SITUAÇÃO"};
        public int getRowCount() { return peixes.size(); }
        public int getColumnCount() { return colunas.length; }
        public String getColumnName(int c) { return colunas[c]; }
        public Class<?> getColumnClass(int c) { return c == 0 || c == 3 ? Integer.class : c == 2 ? Double.class : String.class; }
        public Object getValueAt(int linha, int coluna) {
            Peixe p = peixes.get(linha);
            return switch (coluna) {
                case 0 -> p.getId(); case 1 -> p.getEspecie(); case 2 -> p.getPreco();
                case 3 -> p.getEstoque(); case 4 -> situacao(p.getEstoque());
                default -> throw new IndexOutOfBoundsException();
            };
        }
    }

    static Font font(int size, boolean bold) { return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size); }
    static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel l = new JLabel(text); l.setFont(font(size, bold)); definirCor(l, color); l.setAlignmentX(LEFT_ALIGNMENT);
        l.setMinimumSize(new Dimension(0, l.getPreferredSize().height)); return l;
    }
    static JPanel transparent(LayoutManager layout) { JPanel p = new JPanel(layout); p.setOpaque(false); p.setAlignmentX(LEFT_ALIGNMENT); return p; }
    static JPanel vertical() { JPanel p = transparent(null); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); return p; }
    static Rounded card() { Rounded p = new Rounded(Color.WHITE, null); p.setBorder(new EmptyBorder(17, 17, 17, 17)); return p; }
    static JButton primary(String text) {
        JButton b = new JButton(text); b.setFont(font(12, true)); b.setBackground(TEAL); b.setForeground(Color.WHITE);
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.putClientProperty("JButton.buttonType", "roundRect"); return b;
    }
    static void campo(JPanel painel, String nome, JComponent campo) {
        JLabel rotulo = label(nome, 11, true, INK); rotulo.setLabelFor(campo);
        painel.add(rotulo); painel.add(Box.createVerticalStrut(6));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        campo.setPreferredSize(new Dimension(110, 36)); campo.setAlignmentX(LEFT_ALIGNMENT);
        painel.add(campo); painel.add(Box.createVerticalStrut(10));
    }
    static DocumentListener change(Runnable run) {
        return new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { run.run(); }
            public void removeUpdate(DocumentEvent e) { run.run(); }
            public void changedUpdate(DocumentEvent e) { run.run(); }
        };
    }
    static class Rounded extends JPanel {
        final Color first, second;
        Rounded(Color first, Color second) { this.first = first; this.second = second; setOpaque(false); setAlignmentX(LEFT_ALIGNMENT); }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(second == null ? corFundo(first) : new GradientPaint(0, 0, first, getWidth(), getHeight(), second));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            if (Color.WHITE.equals(first)) { g2.setColor(corFundo(LINE)); g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18); }
            g2.dispose(); super.paintComponent(g);
        }
    }
    static class FishIcon implements Icon {
        final int size; final Color color;
        FishIcon(int size, Color color) { this.size = size; this.color = color; }
        public int getIconWidth() { return size; } public int getIconHeight() { return size; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p = (Graphics2D) g.create(); p.translate(x,y); p.scale(size/40.0,size/40.0);
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setColor(corTexto(color)); p.fillOval(9,10,27,19);
            p.fillPolygon(new int[]{2,14,2}, new int[]{9,20,31}, 3);
            p.fillPolygon(new int[]{19,25,29}, new int[]{12,5,14}, 3);
            p.setColor(new Color(247,252,250)); p.fillOval(29,16,3,3); p.dispose();
        }
    }
    static class SearchIcon implements Icon {
        public int getIconWidth() { return 18; } public int getIconHeight() { return 18; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p = (Graphics2D)g.create(); p.setColor(corTexto(MUTED)); p.setStroke(new BasicStroke(1.7f));
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.drawOval(x+2,y+2,9,9); p.drawLine(x+10,y+10,x+15,y+15); p.dispose();
        }
    }
    static class ThemeIcon implements Icon {
        final boolean sol;
        ThemeIcon(boolean sol) { this.sol = sol; }
        public int getIconWidth() { return 18; }
        public int getIconHeight() { return 18; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p = (Graphics2D) g.create();
            p.translate(x, y);
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setColor(c.getForeground()); p.setStroke(new BasicStroke(1.5f));
            if (sol) {
                p.drawOval(5, 5, 8, 8);
                for (int i = 0; i < 8; i++) {
                    double angulo = i * Math.PI / 4;
                    p.drawLine((int)(9 + 6 * Math.cos(angulo)), (int)(9 + 6 * Math.sin(angulo)),
                        (int)(9 + 8 * Math.cos(angulo)), (int)(9 + 8 * Math.sin(angulo)));
                }
            } else {
                java.awt.geom.Area lua = new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(2, 2, 14, 14));
                lua.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(7, -1, 14, 14)));
                p.fill(lua);
            }
            p.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { configurarTema(); new LojaPeixes().setVisible(true); });
    }
}
