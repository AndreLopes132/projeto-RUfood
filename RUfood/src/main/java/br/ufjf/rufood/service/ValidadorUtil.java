// Abel Gomes da Silva - 202535040
// André Silva Lopes - 202576022
// Artur Barcelos Damasceno - 202576038
// Lucas Grassano Dias Gonçalves - 202535026

package br.ufjf.rufood.service;

import br.ufjf.rufood.exceptions.ValidacaoException;

public class ValidadorUtil {
    private static final int[] PESO_CNPJ1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESO_CNPJ2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    public ValidadorUtil() {}

    // Esse método é um verificador que impede um dado de texto essencial seja cadastrado em branco, nulo ou preenchido apenas por espaços.
    public static void validarTextoObrigatorio(String valor, String nomeCampo) throws ValidacaoException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacaoException("O campo '" + nomeCampo + "' é obrigatório.");
        }
    }

    // Confere o formato basico de um e-mail: algo antes e depois do @, sem espaços (ex.: ana@email.com).
    public static void validarEmail(String email) throws ValidacaoException {
        validarTextoObrigatorio(email, "Email");
        String texto = email.trim();
        int posicaoArroba = texto.indexOf('@');
        if (posicaoArroba <= 0 || posicaoArroba == texto.length() - 1
                || texto.indexOf('@', posicaoArroba + 1) != -1 || texto.contains(" ")) {
            throw new ValidacaoException("E-mail invalido. Use o formato nome@dominio.com");
        }
    }

    public static boolean isCpfValido(String cpf) {
        if (cpf == null) { return false; }

        // A expressão "\\D" verifica tudo que não é dígito numérico.
        // Assim, esse código remove todos os pontos, traços ou espaços da string(Ex: 123.456.789-21 -> 12345678921).
        String numeros = cpf.replaceAll("\\D", "");

        // A expressão (\\d) confere o primeiro dígito da String.
        // A outra parte \\1{10} verifica se tem 11 dígitos e se não são todos iguais (1 dígito + 10 repetições = 11).
        if (numeros.length() != 11 || numeros.matches("(\\d)\\1{10}")) { return false; }

        int digito1 = calcularDigitoCPF(numeros, 9, 10);
        int digito2 = calcularDigitoCPF(numeros, 10, 11);
        return digito1 == (numeros.charAt(9) - '0') && digito2 == (numeros.charAt(10) - '0'); // Para transformar um caractere numérico em seu valor inteiro, utilizamos a tabela ASCII(Exemplo: '5' - '0' = 53 - 48 = 5).
    }

    private static int calcularDigitoCPF(String numeros, int quantidadeDeDigitos, int pesoInicial) {
        int soma = 0;
        for(int i = 0; i < quantidadeDeDigitos; i++) {
            soma+= (numeros.charAt(i) - '0') * (pesoInicial - i);
        }
        int resto = (soma * 10) % 11;
        return (resto == 10) ? 0 : resto;
    }

    public static boolean isCnpjValido(String cnpj) {
        if (cnpj == null) { return false; }

        String numeros = cnpj.replaceAll("\\D", "");

        // Verifica se tem 14 dígitos e se não são todos iguais (1 dígito + 13 repetições = 14).
        if (numeros.length() != 14 || numeros.matches("(\\d)\\1{13}")) { return false; }

        int digito1 = calcularDigitoCNPJ(numeros, 12, PESO_CNPJ1);
        int digito2 = calcularDigitoCNPJ(numeros, 13, PESO_CNPJ2);
        return digito1 == (numeros.charAt(12) - '0') && digito2 == (numeros.charAt(13) - '0');
    }

    private static int calcularDigitoCNPJ(String numeros, int quantidadeDeDigitos, int[] peso) {
        int soma = 0;
        for(int i = 0; i < quantidadeDeDigitos; i++) {
            soma+= (numeros.charAt(i) - '0') * peso[i];
        }
        int resto = soma % 11;
        return (resto < 2) ? 0 : (11 - resto);
    }
}