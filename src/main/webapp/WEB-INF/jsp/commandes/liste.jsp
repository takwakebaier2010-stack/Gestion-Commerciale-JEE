<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<%
    List<Commande> commandes = (List<Commande>) request.getAttribute("commandes");
    String fClient = (String) request.getAttribute("client");
    String fStatut = (String) request.getAttribute("statut");
    String fDu = (String) request.getAttribute("du");
    String fAu = (String) request.getAttribute("au");
    String[] statuts = {"BROUILLON", "VALIDEE", "PARTIELLEMENT_LIVREE", "LIVREE", "ANNULEE"};
%>

<div class="card">
    <div class="card-titre">
        <h2>Rechercher une commande</h2>
        <% if (Droits.autorise(uCourant, "commandes", true)) { %>
            <a class="btn" href="<%= ctx %>/commandes?action=nouveau">Nouvelle commande</a>
        <% } %>
    </div>
    <form method="get" action="<%= ctx %>/commandes" class="filtres">
        <div>
            <label for="client">Client</label>
            <input type="text" id="client" name="client" value="<%= Util.h(fClient) %>" placeholder="Nom du client">
        </div>
        <div>
            <label for="statut">Statut</label>
            <select id="statut" name="statut">
                <option value="">Tous les statuts</option>
                <% for (String s : statuts) { %>
                    <option value="<%= s %>" <%= s.equals(fStatut) ? "selected" : "" %>><%= Util.libelleStatut(s) %></option>
                <% } %>
            </select>
        </div>
        <div>
            <label for="du">Du</label>
            <input type="date" id="du" name="du" value="<%= Util.h(fDu) %>">
        </div>
        <div>
            <label for="au">Au</label>
            <input type="date" id="au" name="au" value="<%= Util.h(fAu) %>">
        </div>
        <button type="submit" class="btn">Rechercher</button>
        <a class="btn btn-clair" href="<%= ctx %>/commandes">Effacer</a>
    </form>
</div>

<div class="card">
    <div class="tableau">
    <table>
        <thead><tr><th>Numéro</th><th>Date</th><th>Client</th><th>Statut</th><th class="nombre">Total HT</th><th class="nombre">Total TTC</th></tr></thead>
        <tbody>
        <% if (commandes.isEmpty()) { %><tr><td colspan="6" class="vide">Aucune commande ne correspond à la recherche.</td></tr><% } %>
        <% for (Commande c : commandes) { %>
            <tr>
                <td><a href="<%= ctx %>/commandes?action=detail&id=<%= c.getIdCommande() %>"><%= Util.h(c.getNumero()) %></a></td>
                <td><%= Util.date(c.getDateCommande()) %></td>
                <td><%= Util.h(c.getClientNom()) %></td>
                <td><%= Util.badge(c.getStatut()) %></td>
                <td class="nombre"><%= Util.money(c.getMontantHt()) %> DT</td>
                <td class="nombre"><%= Util.money(c.getMontantTtc()) %> DT</td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
