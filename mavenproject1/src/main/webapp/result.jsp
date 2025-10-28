<%-- 
    Document   : result
    Created on : 27/10/2025, 4:56:10 a. m.
    Author     : leon
--%>

<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Pokédex</title>
  <style>
    /* ===== Fondo Colores ===== */
    body{
      font-family: Arial, sans-serif;
      margin:0; min-height:100vh;
      background: linear-gradient(to bottom,
        #ff1c1c 0%, #ff1c1c 45%,
        #000 45%, #000 55%,
        #fff 55%, #fff 100%);
      display:flex; flex-direction:column; align-items:center;
      padding:40px 16px;
    }
    .wrap{width:100%; max-width:960px;}

    .btn{padding:8px 14px;border:none;border-radius:10px;background:#ffcc01;color:#000;font-weight:bold;cursor:pointer;text-decoration:none;box-shadow:0 4px #b38b00;transition:.2s}
    .btn:hover{background:#ffe65b;box-shadow:0 2px #b38b00;transform:translateY(2px)}

    .card{display:flex;flex-wrap:wrap;gap:20px;background:rgba(255,255,255,.92);border-radius:16px;box-shadow:0 8px 20px rgba(0,0,0,.2);padding:20px;margin-top:20px;border:3px solid #000}
    .pic img{width:150px;height:150px;image-rendering:pixelated}
    .info{flex:1;min-width:250px}
    h2{margin:0 0 10px;font-size:1.8em}
    h3{margin:14px 0 6px;text-decoration:underline}

    /* Base de chips */
    .tag{display:inline-block;color:#fff;padding:5px 10px;border-radius:999px;font-size:.9em;margin:3px;background:#ff1c1c} /* por defecto rojo */

    /* ===== COLORES POR TIPO – mayor especificidad ===== */
    .tag.tipo-agua{background:#3dbff3;color:#000}
    .tag.tipo-fuego{background:#ff5b5b}
    .tag.tipo-planta{background:#78c850}
    .tag.tipo-electrico{background:#f8d030;color:#000}
    .tag.tipo-lucha{background:#a8a8a8;color:#000}
    .tag.tipo-fantasma{background:#a870f8}
    .tag.tipo-veneno{background:#b97fc9}
    .tag.tipo-tierra{background:#e2bf65;color:#000}
    .tag.tipo-volador{background:#a890f0}
    .tag.tipo-hielo{background:#98d8d8;color:#000}
    .tag.tipo-psiquico{background:#f85888}
    .tag.tipo-bicho{background:#a8b820}
    .tag.tipo-roca{background:#b8a038}
    .tag.tipo-acero{background:#b8b8d0;color:#000}
    .tag.tipo-dragon{background:#7038f8}
    .tag.tipo-siniestro{background:#705848}
    .tag.tipo-hada{background:#f0b6bc;color:#000}

    .stats{display:flex;flex-wrap:wrap;gap:6px}
    .stats div{background:#eee;padding:5px 10px;border-radius:999px;font-size:.9em;border:1px solid #ccc}
  </style>
</head>
<body>
  <div class="wrap">
    <a class="btn" href="<%= request.getContextPath() %>/index.jsp">&#8592; Volver</a>

    <%
      String error = (String) request.getAttribute("error");
      if (error != null) {
    %>
      <div class="card">
        <h2>Error</h2>
        <p><%= error %></p>
      </div>
    <%
      } else {
        String name = (String) request.getAttribute("name");
        Integer id = (Integer) request.getAttribute("id");
        Integer height = (Integer) request.getAttribute("height");
        Integer weight = (Integer) request.getAttribute("weight");
        String sprite = (String) request.getAttribute("sprite");
        List<String> types = (List<String>) request.getAttribute("types");
        List<String> abilities = (List<String>) request.getAttribute("abilities");
        List<String> stats = (List<String>) request.getAttribute("stats");

        Map<String, String> traducciones = new HashMap<>();
        traducciones.put("hp","Puntos de salud");
        traducciones.put("attack","Ataque");
        traducciones.put("defense","Defensa");
        traducciones.put("special-attack","Ataque especial");
        traducciones.put("special-defense","Defensa especial");
        traducciones.put("speed","Velocidad");

        // Tipo principal (para colorear)
        String tipoPrincipal = (types!=null && !types.isEmpty()) ? types.get(0).toLowerCase() : "";
        String claseColor;
        switch (tipoPrincipal) {
          case "agua": claseColor="tipo-agua"; break;
          case "fuego": claseColor="tipo-fuego"; break;
          case "planta": claseColor="tipo-planta"; break;
          case "eléctrico": case "electrico": claseColor="tipo-electrico"; break;
          case "lucha": claseColor="tipo-lucha"; break;
          case "fantasma": claseColor="tipo-fantasma"; break;
          case "veneno": claseColor="tipo-veneno"; break;
          case "tierra": claseColor="tipo-tierra"; break;
          case "volador": claseColor="tipo-volador"; break;
          case "hielo": claseColor="tipo-hielo"; break;
          case "psíquico": case "psiquico": claseColor="tipo-psiquico"; break;
          case "bicho": claseColor="tipo-bicho"; break;
          case "roca": claseColor="tipo-roca"; break;
          case "acero": claseColor="tipo-acero"; break;
          case "dragón": case "dragon": claseColor="tipo-dragon"; break;
          case "siniestro": claseColor="tipo-siniestro"; break;
          case "hada": claseColor="tipo-hada"; break;
          default: claseColor=""; break;
        }
    %>

    <div class="card">
      <div class="pic">
        <% if (sprite != null) { %>
          <img src="<%= sprite %>" alt="sprite">
        <% } %>
      </div>

      <div class="info">
        <h2><%= name %> <small style="color:#555">#<%= id %></small></h2>
        <p><b>Altura:</b> <%= height %></p>
        <p><b>Peso:</b> <%= weight %></p>

        <h3>Tipo(s)</h3>
        <% if (types != null) { for (String t : types) { %>
          <span class="tag <%= claseColor %>"><%= t %></span>
        <% }} %>

        <h3>Habilidades</h3>
        <% if (abilities != null) { for (String a : abilities) { %>
          <span class="tag <%= claseColor %>"><%= a %></span>
        <% }} %>

        <h3>Estadísticas</h3>
        <div class="stats">
          <%
            if (stats != null) {
              for (String s : stats) {
                String[] partes = s.split(":");
                String statName = partes[0].trim();
                String statValue = partes[1].trim();
                String traducida = traducciones.getOrDefault(statName, statName);
          %>
              <div><%= traducida %>: <%= statValue %></div>
          <%
              }
            }
          %>
        </div>
      </div>
    </div>

    <%
      }
    %>
  </div>
</body>
</html>
