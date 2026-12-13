<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<%
    List<Facture> factures = (List<Facture>) request.getAttribute("factures");
    String fNumero = (String) request.getAttribute("numero");
    String fClient = (String) request.getAttribute("client");
    String fStatut = (String) request.getAttribute("statut");
    String[] statuts = {"NON_REGLEE", "PARTIELLEMENT_REGLEE", "REGLEE", "ANNULEE"};
%>

<div class="card">
    <form method="get" action="<%= ctx %>/factures" class="filtres">
        <div>
            <label for="numero">Numéro de facture</label>
            <input type="text" id="numero" name="numero" value="<%= Util.h(fNumero) %>">
        </div>
        <div>
            <label for="client">Client</label>
            <input type="text" id="client" name="client" value="<%= Util.h(fClient) %>">
        </div>
        <div>
            <label for="statut">Statut de règlement</label>
            <select id="statut" name="statut">
                <option value="">Tous</option>
                <% for (String s : statuts) { %>
                    <option value="<%= s %>" <%= s.equals(fStatut) ? "selected" : "" %>><%= Util.libelleStatut(s) %></option>
                <% } %>
            </select>
        </div>
        <button type="submit" class="btn">Rechercher</button>
        <a class="btn btn-clair" href="<%= ctx %>/factures">Effacer</a>
    </form>
    <p class="aide" style="margin-bottom:0">Pour créer une facture, ouvrez une commande livrée puis cliquez sur « Créer une facture ».</p>
</div>

<div class="card">
    <div class="tableau">
    <table>
        <thead><tr><th>Numéro</th><th>Date</th><th>Client</th><th>Statut</th><th class="nombre">Total TTC</th><th class="nombre">Déjà réglé</th><th class="nombre">Reste à payer</th></tr></thead>
        <tbody>
        <% if (factures.isEmpty()) { %><tr><td colspan="7" class="vide">Aucune facture ne correspond à la recherche.</td></tr><% } %>
        <% for (Facture f : factures) { boolean annulee = f.getStatut().equals("ANNULEE"); %>
            <tr>
                <td><a href="<%= ctx %>/factures?action=detail&id=<%= f.getIdFacture() %>"><%= Util.h(f.getNumero()) %></a></td>
                <td><%= Util.date(f.getDateFacture()) %></td>
                <td><%= Util.h(f.getClientNom()) %></td>
                <td><%= Util.badge(f.getStatut()) %></td>
                <td class="nombre"><%= Util.money(f.getMontantTtc()) %> DT</td>
                <td class="nombre"><%= annulee ? "-" : Util.money(f.getTotalRegle()) + " DT" %></td>
                <td class="nombre"><%= annulee ? "-" : Util.money(f.getResteAPayer()) + " DT" %></td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
