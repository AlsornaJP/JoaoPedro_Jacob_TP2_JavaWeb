package saude.model;

/**
 * Representa um paciente do sistema de saúde.
 * Exercício 4: objeto Paciente usado como Dummy — passado ao método mas não utilizado na lógica.
 */
public class Paciente {

    private String id;
    private String nome;
    private String cpf;

    public Paciente(String id, String nome, String cpf) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getCpf() { return cpf; }

    @Override
    public String toString() {
        return "Paciente{id='" + id + "', nome='" + nome + "'}";
    }
}
