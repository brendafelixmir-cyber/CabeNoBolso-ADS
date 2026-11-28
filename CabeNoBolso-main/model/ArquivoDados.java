package model;

import java.io.*;

public class ArquivoDados {

    public static void salvar(Planejamento planejamento) {
        try (ObjectOutputStream saida = new ObjectOutputStream(
                new FileOutputStream("dados.dat"))) {

            saida.writeObject(planejamento);

        } catch (IOException erro) {
            throw new RuntimeException("Erro ao salvar os dados.");
        }
    }

    public static Planejamento carregar() {
        try (ObjectInputStream entrada = new ObjectInputStream(
                new FileInputStream("dados.dat"))) {

            return (Planejamento) entrada.readObject();

        } catch (IOException | ClassNotFoundException erro) {
            return new Planejamento();
        }
    }
}