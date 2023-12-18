package kamol.coder;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class CryptoBot extends TelegramLongPollingBot {

    @Override
    public String getBotUsername() {
        return "https://t.me/cripto_project_bot"; // Bot user nomi
    }

    @Override
    public String getBotToken() {
        return "8485494259:AAGy-jgwIjBgnwiOU0cLPZqW65y9KSKhJns"; // Bot tokeni
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String text = update.getMessage().getText();
            String chatId = update.getMessage().getChatId().toString();

            if (text.startsWith("/price")) {
                String[] parts = text.split(" ");
                if (parts.length > 1) {
                    String coin = parts[1].toLowerCase();
                    String price = getCryptoPrice(coin);
                    sendText(chatId, "💰 " + coin.toUpperCase() + " narxi: $" + price);
                } else {
                    sendText(chatId, "❌ Foydalanish: /price bitcoin");
                }
            } else if (text.equals("/start")) {
                sendText(chatId, "Salom! Menga /price bitcoin deb yozing.");
            }
        }
    }

    private String getCryptoPrice(String coinId) {
        try {
            String apiUrl = "https://api.coingecko.com/api/v3/simple/price?ids=" + coinId + "&vs_currencies=usd";
            HttpURLConnection conn = (HttpURLConnection) new URL(apiUrl).openConnection();
            conn.setRequestMethod("GET");

            JsonObject json = JsonParser.parseReader(new InputStreamReader(conn.getInputStream())).getAsJsonObject();
            return json.getAsJsonObject(coinId).get("usd").getAsString();
        } catch (Exception e) {
            return "Topilmadi";
        }
    }

    private void sendText(String chatId, String text) {
        try {
            execute(new SendMessage(chatId, text));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws Exception {
        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        botsApi.registerBot(new CryptoBot());
        System.out.println("Bot ishga tushdi...");
    }
}
