<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<%
    List<Produit> produits = (List<Produit>) request.getAttribute("produits");
    String q = (String) request.getAttribute("q");
    boolean peutModifier = Droits.autorise(uCourant, "produits", true);
%>

<div class="card">
    <div class="card-titre">
        <form method="get" action="<%= ctx %>/produits" class="filtres" style="flex:1">
            <div style="max-width:340px">
                <label for="q">Rechercher un produit</label>
                <input type="text" id="q" name="q" value="<%= Util.h(q) %>" placeholder="Référence ou désignation">
            </div>
            <button type="submit" class="btn">Rechercher</button>
            <% if (!q.isEmpty()) { %><a class="btn btn-clair" href="<%= ctx %>/produits">Effacer</a><% } %>
        </form>
        <% if (peutModifier) { %><a class="btn" href="<%= ctx %>/produits?action=nouveau">Ajouter un produit</a><% } %>
    </div>

    <div class="tableau">
    <table>
        <thead><tr><th>Référence</th><th>Désignation</th><th class="nombre">Prix HT</th><th class="nombre">TVA</th><th class="nombre">Stock</th><th>Disponibilité</th><% if (peutModifier) { %><th></th><% } %></tr></thead>
        <tbody>
        <% if (produits.isEmpty()) { %><tr><td colspan="7" class="vide">Aucun produit trouvé.</td></tr><% } %>
        <% for (Produit p : produits) {
               String dispo;
               if (!p.isActif()) { dispo = "<span class=\"badge gris\">Désactivé</span>"; }
               else if (p.getQuantiteStock() == 0) { dispo = "<span class=\"badge rouge\">Rupture</span>"; }
               else if (p.getQuantiteStock() <= 5) { dispo = "<span class=\"badge orange\">Stock faible</span>"; }
               else { dispo = "<span class=\"badge vert\">Disponible</span>"; }
        %>
            <tr class="<%= p.isActif() ? "" : "inactif" %>">
                <td><%= Util.h(p.getReference()) %></td>
                <td><%= Util.h(p.getDesignation()) %></td>
                <td class="nombre"><%= Util.money(p.getPrixHt()) %> DT</td>
                <td class="nombre"><%= p.getTauxTva().stripTrailingZeros().toPlainString() %> %</td>
                <td class="nombre"><%= p.getQuantiteStock() %></td>
                <td><%= dispo %></td>
                <% if (peutModifier) { %>
                <td class="nombre">
                    <a href="<%= ctx %>/produits?action=modifier&id=<%= p.getIdProduit() %>">Modifier</a>
                    <form method="post" action="<%= ctx %>/produits">
                        <input type="hidden" name="action" value="<%= p.isActif() ? "desactiver" : "activer" %>">
                        <input type="hidden" name="id" value="<%= p.getIdProduit() %>">
                        <button type="submit" class="btn btn-clair btn-petit"><%= p.isActif() ? "Désactiver" : "Réactiver" %></button>
                    </form>
                </td>
                <% } %>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
