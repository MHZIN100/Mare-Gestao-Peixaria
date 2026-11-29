package c;

public class Peixe {
    private int id;
    private String especie;
    private double preco;
    private int estoque;

    // Construtor vazio
    public Peixe() {}

    // Construtor para inserção (sem ID)
    public Peixe(String especie, double preco, int estoque) {
        this.especie = especie;
        this.preco = preco;
        this.estoque = estoque;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }

    public int getEstoque() { return estoque; }
    public void setEstoque(int estoque) { this.estoque = estoque; }

    @Override
    public String toString() {
        return String.format("ID: %d | Espécie: %s | Preço: R$ %.2f | Estoque: %d un.",
                             id, especie, preco, estoque);
    }
}
