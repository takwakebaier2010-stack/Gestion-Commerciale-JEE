<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<%
    List<BonLivraison> bons = (List<BonLivraison>) request.getAttribute("bons");
    String fNumero = (String) request.getAttribute("numero");
    String fClient = (String) request.getAttribute("client");
    String fStatut = (String) request.getAttribute("statut");
%>

<div class="card">
    <form method="get" action="<%= ctx %>/livraisons" class="filtres">
        <div>
            <label for="numero">Numéro du BL</label>
            <input type="text" id="numero" name="numero" value="<%= Util.h(fNumero) %>">
        </div>
        <div>
            <label for="client">Client</label>
            <input type="text" id="client" name="client" value="<%= Util.h(fClient) %>">
        </div>
        <div>
            <label for="statut">Statut</label>
            <select id="statut" name="statut">
                <option value="">Tous</option>
                <option value="EMIS" <%= "EMIS".equals(fStatut) ? "selected" : "" %>>Émis</option>
                <option value="ANNULE" <%= "ANNULE".equals(fStatut) ? "selected" : "" %>>Annulé</option>
            </select>
        </div>
        <button type="submit" class="btn">Rechercher</button>
        <a class="btn btn-clair" href="<%= ctx %>/livraisons">Effacer</a>
    </form>
    <p class="aide" style="margin-bottom:0">Pour créer un bon de livraison, ouvrez une commande validée puis cliquez sur « Créer un bon de livraison ».</p>
</div>

<div class="card">
    <div class="tableau">
    <table>
        <thead><tr><th>Numéro</th><th>Date</th><th>Commande</th><th>Client</th><th>Statut</th></tr></thead>
        <tbody>
        <% if (bons.isEmpty()) { %><tr><td colspan="5" class="vide">Aucun bon de livraison.</td></tr><% } %>
        <% for (BonLivraison b : bons) { %>
            <tr>
                <td><a href="<%= ctx %>/livraisons?action=detail&id=<%= b.getIdBl() %>"><%= Util.h(b.getNumero()) %></a></td>
                <td><%= Util.date(b.getDateBl()) %></td>
                <td><a href="<%= ctx %>/commandes?action=detail&id=<%= b.getIdCommande() %>"><%= Util.h(b.getCommandeNumero()) %></a></td>
                <td><%= Util.h(b.getClientNom()) %></td>
                <td><%= Util.badge(b.getStatut()) %></td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
