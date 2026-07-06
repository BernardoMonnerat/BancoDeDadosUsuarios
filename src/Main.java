import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/bdd?useSSL=false&serverTimeZone=UTC&allowPublicKeyRetrieval=true";
        String usuario = "root";
        String senha = "berdego";

        try(Connection conexao = DriverManager.getConnection(url, usuario, senha)){
            List<Usuario> users = new ArrayList<>();

            //inserirUsuario(conexao, users);

            //apagarUsuario(conexao, users);

            //updateUsuario(conexao, users);

            consultarUsuarios(conexao);

        }catch(SQLException e){
            throw new RuntimeException("Erro: " + e.getMessage());
        }


    }

    public static void inserirUsuario(Connection connection, List<Usuario> users){

        Scanner sc = new Scanner(System.in);
        String sql = "INSERT INTO usuarios(nome, email) VALUES(?,?)";

        try(PreparedStatement stat = connection.prepareStatement(sql)){

            System.out.println("Insira seu nome: ");
            String nomeUsuario = sc.nextLine();
            System.out.println("Insira seu email: ");
            String emailUsuario = sc.nextLine();


            stat.setString(1, nomeUsuario);
            stat.setString(2, emailUsuario);

            int linhas = stat.executeUpdate();


            if(linhas > 0){
                System.out.println("Sucesso. Usuario registrado!");
                Usuario user =  new Usuario(nomeUsuario, emailUsuario);
                users.add(user);
            }else{
                System.out.println("Erro ao cadastrar usuario!");
            }

            sc.close();
        }catch(SQLException e){
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }

    public static void apagarUsuario(Connection connection, List<Usuario> users){

        Scanner sc = new Scanner(System.in);
        String sql = "DELETE FROM usuarios WHERE usuarios.nome = ?";

        try(PreparedStatement stat = connection.prepareStatement(sql)){
            System.out.println("Digite o nome do usuario que deseja apagar: ");
            String nomeUsuario = sc.nextLine();

            stat.setString(1, nomeUsuario);

            Integer linhas = stat.executeUpdate();

            if(linhas > 0){

                System.out.println("Sucesso. Usuario apagado!");
                users.removeIf(u -> u.getName().equalsIgnoreCase(nomeUsuario));
            }else{
                System.out.println("Erro ao apagar usuario!");
            }

        }catch(SQLException e){
            throw new RuntimeException("ERROR: " + e.getMessage());
        }
    }

    public static void updateUsuario(Connection connection, List<Usuario> users){

        Scanner sc = new Scanner(System.in);
        String sql = "UPDATE usuarios SET email = ? WHERE usuarios.nome = ?";

        try(PreparedStatement stat = connection.prepareStatement(sql)){
            System.out.println("Digite o nome do usuario que deseja atualizar: ");
            String nomeUsuario = sc.nextLine();
            System.out.println("Digite o novo email: ");
            String emailUsuario = sc.nextLine();

            stat.setString(1, emailUsuario);
            stat.setString(2, nomeUsuario);

            Integer linhas = stat.executeUpdate();

            if(linhas > 0){
                System.out.println("Sucesso. Usuario atualizado!");
                Usuario user = users.stream()
                        .filter(u -> u.getName().equalsIgnoreCase(nomeUsuario))
                        .findFirst()
                        .orElse(null);

                if(user != null){
                user.setEmail(emailUsuario);
                }
            }else{
                System.out.println("Erro ao atualizar usuario! (Usuário não encontrado no banco)");
            }

        }catch(SQLException e){
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }

    public static void consultarUsuarios(Connection connection){

        Scanner sc = new Scanner(System.in);
        String sql = "SELECT nome, email, id FROM usuarios WHERE usuarios.id = ?";

        try(PreparedStatement stat = connection.prepareStatement(sql)){
            System.out.println("Digite o id do usuario que deseja efetuar a busca: ");
            Integer idUsuario = sc.nextInt();

            stat.setInt(1, idUsuario);

            try(ResultSet rs = stat.executeQuery()){
                if(rs.next()){
                    String nomeUsuario = rs.getString("nome");
                    String emailUsuario = rs.getString("email");
                    System.out.println("ID: " + idUsuario + ", Nome: " + nomeUsuario + ", Email: " + emailUsuario + ".");
                } else{
                    System.out.println("ERRO: usuario não encontrado!");
                    System.out.println("Usuario não encontrado para o ID: " + idUsuario);
                }
            }

        }catch(SQLException e) {
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }

}
