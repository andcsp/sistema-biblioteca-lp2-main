import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Biblioteca {

    private List<ItemDoAcervo> acervo;
    private List<Usuario> listaDeUsuarios;
    private List<Emprestimo> registrosDeEmprestimos;
    private static final int PRAZO_EMPRESTIMO_DIAS = 14;
    private static final int PRAZO_EMPRESTIMO_DIAS_DVD = 3;
    private static final double VALOR_MULTA_DIA = 0.75;

    public Biblioteca() {
        this.acervo = new ArrayList<>();
        this.listaDeUsuarios = new ArrayList<>();
        this.registrosDeEmprestimos = new ArrayList<>();
    }

    public void realizarEmprestimo(String idUsuario, String titulo) {
        // 1 - Buscar os objetos usuario e livro
        Usuario usuarioDoEmprestimo = pesquisarUsuarioPorId(idUsuario);
        if (usuarioDoEmprestimo == null) {
            System.out.println("Erro: usuário não cadastrado.");
            return;
        }
        ItemDoAcervo itemDoEmprestimo = pesquisarItemPorTitulo(titulo);
        if (itemDoEmprestimo == null) {
            System.out.println("Erro: item não cadastrado.");
            return;
        }
        // 2 - Validar a regra de negocio (verificar se o livro está disponível)
        if (itemDoEmprestimo.getStatus() == StatusLivro.EMPRESTADO) {
            System.out.println("Erro: livro já emprestrado.");
            return;
        }
        // 3 - Realizar o registro (Criar objeto do tipo Emprestimo e adiciona-lo ao registroDeEmprestimos)
        itemDoEmprestimo.setStatus(StatusLivro.EMPRESTADO);
        LocalDate dataEmprestimo = LocalDate.now();
        LocalDate dataDevolucaoPrevista = dataEmprestimo.plusDays(PRAZO_EMPRESTIMO_DIAS);
        if (itemDoEmprestimo instanceof DVD) {
            dataDevolucaoPrevista = dataEmprestimo.plusDays(PRAZO_EMPRESTIMO_DIAS_DVD);
        } else {
            dataDevolucaoPrevista = dataEmprestimo.plusDays(PRAZO_EMPRESTIMO_DIAS);
        }
        Emprestimo emprestimo = new Emprestimo(itemDoEmprestimo, usuarioDoEmprestimo, dataEmprestimo, dataDevolucaoPrevista);
        registrosDeEmprestimos.add(emprestimo);
        System.out.println("Emprestimo realizado com sucesso!");
        System.out.println("O item '" + itemDoEmprestimo.getTitulo()
                + "' foi emprestado para o usuário " + usuarioDoEmprestimo.getNome()
                + " na data " + emprestimo.getDataEmprestimo()
                + " e tem de ser devolvido em " + emprestimo.getDataDevolucaoPrevista());

    }

    public Emprestimo buscarEmprestimoAtivoPorItem(ItemDoAcervo item) {
        for (Emprestimo emprestimo : registrosDeEmprestimos) {
            if (emprestimo.getItem().getTitulo().equalsIgnoreCase(item.getTitulo())) {
                if (emprestimo.getDataDevolucaoReal() == null) {
                    return emprestimo;
                }
            }
        }
        return null;
    }

    public void realizarDevolucao(String titulo) {
        ItemDoAcervo item = pesquisarItemPorTitulo(titulo);
        if (item == null) {
            System.out.println("Erro: esse item não está cadastrado.");
            return;
        }
        Emprestimo emprestimo = buscarEmprestimoAtivoPorItem(item);
        if (emprestimo == null) {
            System.out.println("Erro: esse emprestimo não existe.");
            return;
        }
        LocalDate hoje = LocalDate.now();
        long dias = ChronoUnit.DAYS.between(emprestimo.getDataDevolucaoPrevista(), hoje);

        if (dias > 0) {
            double multa = dias * VALOR_MULTA_DIA;
            System.out.println("Item devolvido. Você precisa pagar uma multa de R$" + multa);
        } else {
            System.out.println("Item devolvido.");
        }
        emprestimo.getItem().setStatus(StatusLivro.DISPONIVEL);
        emprestimo.setDataDevolucaoReal(hoje);
    }

    public ItemDoAcervo pesquisarItemPorTitulo(String titulo) {
        for (ItemDoAcervo item : this.acervo) {
            if (item.getTitulo().equalsIgnoreCase(titulo)) {
                return item;
            }
        }
        return null;
    }

    public Usuario pesquisarUsuarioPorId(String id) {
        for (Usuario usuario : this.listaDeUsuarios) {
            if (usuario.getId().equals(id)) {
                return usuario;
            }
        }
        return null;
    }

    public List<ItemDoAcervo> buscar(String termo) {
        List<ItemDoAcervo> resultados = new ArrayList<>();

        for (ItemDoAcervo item : this.acervo) {
            if (item.getTitulo().toLowerCase().contains(termo.toLowerCase())) {
                resultados.add(item);
                continue;
            }

            if (item instanceof Livro) {
                Livro livro = (Livro) item;
                if (livro.getAutor().toLowerCase().contains(termo.toLowerCase())) {
                    resultados.add(item);
                }
            }
        }
        return resultados;
    }

    public void listarAcervo() {
        System.out.println("Itens no Acervo");
        for (var item : acervo) {
            System.out.println(item);
        }
    }

    public void cadastrarItem(ItemDoAcervo item) {
        if (item instanceof Validavel) {
            if (((Validavel) item).validar()) {
                acervo.add(item);
                System.out.println("[✓] Sucesso: Item cadastrado -> " + item.getTitulo());
            } else {
                System.out.println("[X] Erro de Validação: Verifique os dados do item -> " + item.getTitulo());
            }
        } else {
            // Se o item não precisa ser validado (ex: Revista, DVD), cadastra direto
            acervo.add(item);
            System.out.println("[✓] Sucesso: Item sem restrição cadastrado -> " + item.getTitulo());
        }
    }

    public void cadastrarUsuario(Usuario usuario) {
        if (usuario instanceof Validavel && ((Validavel) usuario).validar()) {
            listaDeUsuarios.add(usuario);
            System.out.println("[Sucesso] Usuário cadastrado: " + usuario.getNome());
        } else {
            System.out.println("[Erro] Usuário inválido! Nome deve ter mais de 3 caracteres.");
        }
    }

    public void imprimirDocumento(Imprimivel objeto) {
        System.out.println("==================================");
        System.out.println(objeto.formatarParaEtiqueta());
        System.out.println("==================================");
    }

    public class Main {
        public static void main(String[] args) {
            Biblioteca bib = new Biblioteca();
            Livro livroValido = new Livro("Memórias Póstumas de Brás Cubas", "Machado de Assis", 1881, "1234567890123");
            Livro livroTituloInvalido = new Livro("", "Autor Qualquer", 2020, "1234567890123");
            Livro livroIsbnInvalido = new Livro("Livro com ISBN ruim", "Autor", 2020, "123");

            Usuario alunoValido = new Aluno("Thiago", "123");
            Usuario alunoNomeInvalido = new Aluno("Ana", "999");

            System.out.println("\n=== TESTE: CADASTRO COM VALIDACAO ===");
            bib.cadastrarItem(livroValido);
            bib.cadastrarItem(livroTituloInvalido);
            bib.cadastrarItem(livroIsbnInvalido);

            bib.cadastrarUsuario(alunoValido);
            bib.cadastrarUsuario(alunoNomeInvalido);

            System.out.println("\n=== TESTE: IMPRIMIVEL + imprimirDocumento ===");
            bib.imprimirDocumento(livroValido);
            bib.imprimirDocumento(alunoValido);


            System.out.println("\n=== TESTE: RESERVA BLOQUEANDO EMPRESTIMO ===");
            bib.realizarEmprestimo("123", "Memórias Póstumas de Brás Cubas");
            bib.realizarDevolucao("Memórias Póstumas de Brás Cubas");

            livroValido.reservar();
            bib.realizarEmprestimo("123", "Memórias Póstumas de Brás Cubas");

            livroValido.cancelarReserva();
            bib.realizarEmprestimo("123", "Memórias Póstumas de Brás Cubas");

            System.out.println("\n=== ACERVO FINAL ===");
            bib.listarAcervo();
        }
    }

}
