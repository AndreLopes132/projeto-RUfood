package br.ufjf.rufood.persistence;

import br.ufjf.rufood.model.Usuario;
import br.ufjf.rufood.model.cupom.Cupom;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

public class PersistenciaJson {
    private final Path caminhoArquivo;
    private final Gson gson;

    public PersistenciaJson() {
        this("dados/rufood.json");
    }

    public PersistenciaJson(String caminho) {
        this.caminhoArquivo = Paths.get(caminho);
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(Usuario.class, new PolimorfismoAdapter<Usuario>())
                .registerTypeAdapter(Cupom.class, new PolimorfismoAdapter<Cupom>())
                .create();
    }

    public void salvar(DadosSistema dados) throws IOException {
        if (caminhoArquivo.getParent() != null) {
            Files.createDirectories(caminhoArquivo.getParent());
        }
        String json = gson.toJson(dados);
        Files.writeString(caminhoArquivo, json, StandardCharsets.UTF_8);
    }

    public DadosSistema carregar() throws IOException {
        if (!Files.exists(caminhoArquivo)) {
            return new DadosSistema();
        }
        String json = Files.readString(caminhoArquivo, StandardCharsets.UTF_8);
        DadosSistema dados = gson.fromJson(json, DadosSistema.class);
        return (dados != null) ? dados : new DadosSistema();
    }
}