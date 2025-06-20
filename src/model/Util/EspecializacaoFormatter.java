package model.Util;


import model.Enums.Especializacao;

public class EspecializacaoFormatter {

   // Formata nome do enum para uma string amigável para exibição
    public static String formatarParaExibicao(String nomeEnum) {
        switch (nomeEnum) {
            case "direitoCriminal":
                return "Direito Criminal";
            case "direitoCivil":
                return "Direito Civil";
            case "direitoDoTrabalho":
                return "Direito do Trabalho";
            case "direitoPrevidenciario":
                return "Direito Previdenciário";
            case "DireitoDoConsumidor":
                return "Direito do Consumidor";
            default:
                // Lógica de fallback para formatação automática (se um novo enum for adicionado e não mapeado)
                String formatted = nomeEnum.replaceAll("([A-Z])", " $1").trim();
                if (formatted.length() > 0) {
                    return formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
                } else {
                    return "";
                }
        }
    }

    // Converter a string de exibição de volta para o nome do enum (para uso em DB ou lógicas)
    public static Especializacao fromExibicaoToEnum(String exibicaoString) throws IllegalArgumentException {
        for (Especializacao espValue : Especializacao.values()) {
            if (formatarParaExibicao(espValue.name()).equals(exibicaoString)) {
                return espValue;
            }
        }
        throw new IllegalArgumentException("String de exibição de especialização não reconhecida: " + exibicaoString);
    }
}