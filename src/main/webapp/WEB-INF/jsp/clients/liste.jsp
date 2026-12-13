<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<%
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    String q = (String) request.getAttribute("q");
    boolean peutModifier = Droits.autorise(uCourant, "clients", true);
%>

<div class="card">
    <div class="card-titre">
        <form method="get" action="<%= ctx %>/clients" class="filtres" style="flex:1">
            <div style="max-width:340px">
                <label for="q">Rechercher un client</label>
                <input type="text" id="q" name="q" value="<%= Util.h(q) %>" placeholder="Nom, téléphone, email, identifiant fiscal">
            </div>
            <button type="submit" class="btn">Rechercher</button>
            <% if (!q.isEmpty()) { %><a class="btn btn-clair" href="<%= ctx %>/clients">Effacer</a><% } %>
        </form>
        <% if (peutModifier) { %><a class="btn" href="<%= ctx %>/clients?action=nouveau">Ajouter un client</a><% } %>
    </div>

    <div class="tableau">
    <table>
        <thead><tr><th>Client</th><th>Téléphone</th><th>Email</th><th>Identifiant fiscal</th><th>État</th><th></th></tr></thead>
        <tbody>
        <% if (clients.isEmpty()) { %>
            <tr><td colspan="6" class="vide">Aucun client trouvé.</td></tr>
        <% } %>
        <% for (Client c : clients) { %>
            <tr class="<%= c.isActif() ? "" : "inactif" %>">
                <td><a href="<%= ctx %>/clients?action=detail&id=<%= c.getIdClient() %>"><%= Util.h(c.getRaisonSociale()) %></a></td>
                <td><%= Util.h(c.getTelephone()) %></td>
                <td><%= Util.h(c.getEmail()) %></td>
                <td><%= Util.h(c.getIdentifiantFiscal()) %></td>
                <td><%= c.isActif() ? "<span class=\"badge vert\">Actif</span>" : "<span class=\"badge gris\">Désactivé</span>" %></td>
                <td class="nombre"><a href="<%= ctx %>/clients?action=detail&id=<%= c.getIdClient() %>">Ouvrir</a></td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
