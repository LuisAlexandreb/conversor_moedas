import com.google.gson.Gson;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.InputMismatchException;
import java.util.Scanner;

public class ConversorMoedas {

    private static final String API_KEY = "22022f743642aa72649252f6";

    private static final String API_URL = "https://v6.exchangerate-api.com/v6/" + API_KEY + "/latest/";

    public static conversor.TaxasDeCambio obterTaxasDeCambio(String moedaBase) {
        String urlCompleta = API_URL + moedaBase;
        Gson gson = new Gson();

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(urlCompleta))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return gson.fromJson(response.body(), conversor.TaxasDeCambio.class);
            } else {
                System.out.println("Erro ao obter taxas de câmbio. Código de status: " + response.statusCode());
                return null;
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Ocorreu um erro na requisição: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int opcao = 0;

        System.out.println("**************************************************");
        System.out.println("Bem-vindo(a) ao Conversor de Moedas!");
        System.out.println("**************************************************");

        while (opcao != 7) {
            System.out.println("\n**************************************************");
            System.out.println("Escolha uma opção de conversão:");
            System.out.println("1. Dólar (USD) para Real Brasileiro (BRL)");
            System.out.println("2. Real Brasileiro (BRL) para Dólar (USD)");
            System.out.println("3. Euro (EUR) para Dólar (USD)");
            System.out.println("4. Dólar (USD) para Euro (EUR)");
            System.out.println("5. Peso Argentino (ARS) para Dólar (USD)");
            System.out.println("6. Dólar (USD) para Peso Argentino (ARS)");
            System.out.println("7. Sair");
            System.out.println("**************************************************");
            System.out.print("Digite o número da opção desejada: ");

            try {
                opcao = scanner.nextInt();
                if (opcao < 1 || opcao > 7) {
                    System.out.println("Opção inválida. Por favor, digite um número de 1 a 7.");
                    continue;
                }

                if (opcao == 7) {
                    System.out.println("Obrigado por usar o conversor. Até mais!");
                    break;
                }

                System.out.print("Digite o valor que você deseja converter: ");
                double valor = scanner.nextDouble();

                String moedaOrigem = "";
                String moedaDestino = "";

                switch (opcao) {
                    case 1:
                        moedaOrigem = "USD";
                        moedaDestino = "BRL";
                        break;
                    case 2:
                        moedaOrigem = "BRL";
                        moedaDestino = "USD";
                        break;
                    case 3:
                        moedaOrigem = "EUR";
                        moedaDestino = "USD";
                        break;
                    case 4:
                        moedaOrigem = "USD";
                        moedaDestino = "EUR";
                        break;
                    case 5:
                        moedaOrigem = "ARS";
                        moedaDestino = "USD";
                        break;
                    case 6:
                        moedaOrigem = "USD";
                        moedaDestino = "ARS";
                        break;
                }

                conversor.TaxasDeCambio taxas = obterTaxasDeCambio(moedaOrigem);

                if (taxas != null && taxas.getConversionRates().containsKey(moedaDestino)) {
                    double taxa = taxas.getConversionRates().get(moedaDestino);
                    double valorConvertido = valor * taxa;
                    System.out.printf("O valor de %.2f %s corresponde a %.2f %s.\n", valor, moedaOrigem, valorConvertido, moedaDestino);
                } else {
                    System.out.println("Não foi possível realizar a conversão. Verifique a moeda de destino.");
                }

            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida. Por favor, digite um número.");
                scanner.next();
            }
        }

        scanner.close();
    }
}