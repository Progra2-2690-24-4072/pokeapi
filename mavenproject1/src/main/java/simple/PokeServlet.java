package simple;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@WebServlet("/pokemon")
public class PokeServlet extends HttpServlet {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    // ===================== TIPOS (ES) =====================
    private static final Map<String, String> TYPE_TRANSLATIONS;
    static {
        Map<String, String> t = new LinkedHashMap<>();
        t.put("normal", "normal");
        t.put("fire", "fuego");
        t.put("water", "agua");
        t.put("grass", "planta");
        t.put("electric", "eléctrico");
        t.put("ice", "hielo");
        t.put("fighting", "lucha");
        t.put("poison", "veneno");
        t.put("ground", "tierra");
        t.put("flying", "volador");
        t.put("psychic", "psíquico");
        t.put("bug", "bicho");
        t.put("rock", "roca");
        t.put("ghost", "fantasma");
        t.put("dragon", "dragón");
        t.put("dark", "siniestro");
        t.put("steel", "acero");
        t.put("fairy", "hada");
        TYPE_TRANSLATIONS = Collections.unmodifiableMap(t);
    }

    // ===================== HABILIDADES (ES) =====================
    // 1) traducciones (rápidas)
    private static final Map<String, String> ABILITY_SEED;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("run-away", "fuga");
        m.put("guts", "agallas");
        m.put("hustle", "entusiasmo");
        m.put("overgrow", "espesura");
        m.put("blaze", "mar llamas");
        m.put("torrent", "torrente");
        m.put("swarm", "enjambre");
        m.put("static", "electricidad estática");
        m.put("lightning-rod", "pararrayos");
        m.put("chlorophyll", "clorofila");
        m.put("shield-dust", "polvo escudo");
        m.put("compound-eyes", "ojos compuestos");
        m.put("keen-eye", "vista lince");
        m.put("intimidate", "intimidación");
        m.put("levitate", "levitación");
        m.put("pressure", "presión");
        m.put("thick-fat", "sebo");
        m.put("early-bird", "madrugador");
        m.put("flame-body", "cuerpo llama");
        m.put("water-absorb", "absorbe agua");
        m.put("volt-absorb", "absorbe electricidad");
        m.put("poison-point", "punto tóxico");
        m.put("inner-focus", "foco interno");
        m.put("cute-charm", "encanto");
        m.put("vital-spirit", "espíritu vital");
        m.put("rock-head", "cabeza roca");
        m.put("shell-armor", "caparazón");
        m.put("hyper-cutter", "corte fuerte");
        m.put("swift-swim", "nado rápido");
        m.put("sniper", "francotirador");
        m.put("adaptability", "adaptable");
        m.put("technician", "experto");
        m.put("super-luck", "afortunado");
        m.put("defiant", "competitivo");
        m.put("rivalry", "rivalidad");
        m.put("soundproof", "insonorizar");
        m.put("suction-cups", "ventosas");
        m.put("moxie", "autoestima");
        m.put("clear-body", "cuerpo puro");
        m.put("magnet-pull", "imán");
        m.put("oblivious", "despiste");
        m.put("synchronize", "sincronía");
        m.put("serene-grace", "dicha");
        m.put("sticky-hold", "viscosidad");
        m.put("anger-point", "ira");
        m.put("justified", "justiciero");
        m.put("iron-barbs", "punta acero");
        m.put("sand-force", "poder arena");
        ABILITY_SEED = Collections.unmodifiableMap(m);
    }

    // 2) Cache
    private static final Map<String, String> ABILITY_NAME_CACHE = new ConcurrentHashMap<>(ABILITY_SEED);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        String q = req.getParameter("q");
        if (q == null || q.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
            return;
        }

        String url = "https://pokeapi.co/api/v2/pokemon/" + q.trim().toLowerCase();

        try {
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "simple-student-demo")
                    .GET()
                    .build();

            HttpResponse<String> httpResponse =
                    CLIENT.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            int status = httpResponse.statusCode();

            if (status == 200) {
                String body = httpResponse.body();
                JsonObject root = JsonParser.parseString(body).getAsJsonObject();

                String name = root.get("name").getAsString();
                int id = root.get("id").getAsInt();
                int height = root.get("height").getAsInt();
                int weight = root.get("weight").getAsInt();

                String sprite = null;
                if (root.has("sprites") && root.get("sprites").isJsonObject()) {
                    JsonObject sprites = root.getAsJsonObject("sprites");
                    if (sprites.has("front_default") && !sprites.get("front_default").isJsonNull()) {
                        sprite = sprites.get("front_default").getAsString();
                    }
                }

                // ===== Tipos (ES) =====
                List<String> types = new ArrayList<>();
                if (root.has("types") && root.get("types").isJsonArray()) {
                    JsonArray arr = root.getAsJsonArray("types");
                    for (int i = 0; i < arr.size(); i++) {
                        JsonObject t = arr.get(i).getAsJsonObject();
                        String typeName = t.getAsJsonObject("type").get("name").getAsString();
                        types.add(TYPE_TRANSLATIONS.getOrDefault(typeName, typeName));
                    }
                }

                // ===== Habilidades (solo nombre ES) =====
                List<String> abilities = new ArrayList<>();
                if (root.has("abilities") && root.get("abilities").isJsonArray()) {
                    JsonArray arr = root.getAsJsonArray("abilities");
                    for (int i = 0; i < arr.size(); i++) {
                        JsonObject a = arr.get(i).getAsJsonObject();
                        String abilityName = a.getAsJsonObject("ability").get("name").getAsString();
                        abilities.add(obtenerNombreHabilidadES(abilityName));
                    }
                }

                // ===== Stats =====
                List<String> stats = new ArrayList<>();
                if (root.has("stats") && root.get("stats").isJsonArray()) {
                    JsonArray arr = root.getAsJsonArray("stats");
                    for (int i = 0; i < arr.size(); i++) {
                        JsonObject s = arr.get(i).getAsJsonObject();
                        int base = s.get("base_stat").getAsInt();
                        String statName = s.getAsJsonObject("stat").get("name").getAsString();
                        stats.add(statName + ": " + base);
                    }
                }

                req.setAttribute("name", capitalize(name));
                req.setAttribute("id", id);
                req.setAttribute("height", height);
                req.setAttribute("weight", weight);
                req.setAttribute("sprite", sprite);
                req.setAttribute("types", types);
                req.setAttribute("abilities", abilities);
                req.setAttribute("stats", stats);
                req.getRequestDispatcher("/result.jsp").forward(req, resp);
                return;

            } else if (status == 404) {
                req.setAttribute("error", "No se encontró ese Pokémon: " + q);
                req.getRequestDispatcher("/result.jsp").forward(req, resp);
                return;
            } else {
                req.setAttribute("error", "La PokeAPI respondió con estado " + status + ". Intenta de nuevo.");
                req.getRequestDispatcher("/result.jsp").forward(req, resp);
                return;
            }

        } catch (Exception ex) {
            req.setAttribute("error", "Ocurrió un problema: " + ex.getMessage());
            req.getRequestDispatcher("/result.jsp").forward(req, resp);
        }
    }

    /**
     * Devuelve el nombre de la habilidad en español. Si no existe en español,
     * intenta en inglés, y si no, devuelve el nombre original.
     * Se apoya en una caché en memoria para minimizar llamadas a la API.
     */
    private String obtenerNombreHabilidadES(String abilityName) {
        // Si ya está en caché, devolver.
        String cached = ABILITY_NAME_CACHE.get(abilityName);
        if (cached != null) return cached;

        // 1) Intentar obtener de la API
        String result = abilityName; // fallback
        try {
            String url = "https://pokeapi.co/api/v2/ability/" + abilityName;
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "simple-student-demo")
                    .GET()
                    .build();
            HttpResponse<String> res =
                    CLIENT.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            if (res.statusCode() == 200) {
                JsonObject root = JsonParser.parseString(res.body()).getAsJsonObject();
                if (root.has("names")) {
                    JsonArray names = root.getAsJsonArray("names");

                    // Buscar español
                    for (int i = 0; i < names.size(); i++) {
                        JsonObject n = names.get(i).getAsJsonObject();
                        String lang = n.getAsJsonObject("language").get("name").getAsString();
                        if ("es".equals(lang)) {
                            result = n.get("name").getAsString();
                            break;
                        }
                    }
                    // Si no hay español, buscar inglés
                    if (result.equals(abilityName)) {
                        for (int i = 0; i < names.size(); i++) {
                            JsonObject n = names.get(i).getAsJsonObject();
                            String lang = n.getAsJsonObject("language").get("name").getAsString();
                            if ("en".equals(lang)) {
                                result = n.get("name").getAsString();
                                break;
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            // error salta
        }

        // 
        if (result != null) result = result.trim();

        // guarda el cache
        ABILITY_NAME_CACHE.put(abilityName, result);
        return result;
    }

    private static String capitalize(String s) {
        if (s == null || s.isBlank()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}
