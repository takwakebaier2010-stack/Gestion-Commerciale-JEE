<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<%
    Commande commande = (Commande) request.getAttribute("commande");
    List<BonLivraison> bons = (List<BonLivraison>) request.getAttribute("bons");
%>

<div class="card">
    <div class="infos">
        <div><div class="etiquette">Commande</div><div class="valeur"><a href="<%= ctx %>/commandes?action=detail&id=<%= commande.getIdCommande() %>"><%= Util.h(commande.getNumero()) %></a></div></div>
        <div><div class="etiquette">Client</div><div class="valeur"><%= Util.h(commande.getClientNom()) %></div></div>
    </div>
</div>

<% if (bons.isEmpty()) { %>
<div class="card centre">
    <p>Il n'y a rien à facturer pour cette commande : aucun bon de livraison, ou tout est déjà facturé.</p>
    <a class="btn" href="<%= ctx %>/commandes?action=detail&id=<%= commande.getIdCommande() %>">Retour à la commande</a>
</div>
<% } else { %>
<form method="post" action="<%= ctx %>/factures">
    <input type="hidden" name="action" value="creer">
    <input type="hidden" name="idCommande" value="<%= commande.getIdCommande() %>">
    <p class="aide">Cochez les bons de livraison à inclure dans la facture. Seules les quantités livrées et pas encore facturées sont proposées.</p>

    <% for (BonLivraison b : bons) {
           BigDecimal ht = BigDecimal.ZERO;
           for (LigneBL l : b.getLignes()) { ht = ht.add(l.getMontantHt()); }
    %>
    <div class="bloc-bl">
        <div class="entete">
            <label><input type="checkbox" name="bl" value="<%= b.getIdBl() %>" checked> Bon de livraison <%= Util.h(b.getNumero()) %></label>
            <span style="margin-left:auto;font-weight:400">Total HT : <%= Util.money(ht) %> DT</span>
        </div>
        <div class="tableau">
        <table>
            <thead><tr><th>Référence</th><th>Désignation</th><th class="nombre">Quantité livrée</th><th class="nombre">Prix HT</th><th class="nombre">Total HT</th></tr></thead>
            <tbody>
            <% for (LigneBL l : b.getLignes()) { %>
                <tr>
                    <td><%= Util.h(l.getReference()) %></td>
                    <td><%= Util.h(l.getDesignation()) %></td>
                    <td class="nombre"><%= l.getQuantiteLivree() %></td>
                    <td class="nombre"><%= Util.money(l.getPrixUnitaireHt()) %></td>
                    <td class="nombre"><%= Util.money(l.getMontantHt()) %></td>
                </tr>
            <% } %>
            </tbody>
        </table>
        </div>
    </div>
    <% } %>

    <div class="actions">
        <button type="submit" class="btn">Créer la facture</button>
        <a class="btn btn-clair" href="<%= ctx %>/commandes?action=detail&id=<%= commande.getIdCommande() %>">Annuler</a>
    </div>
</form>
<% } %>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
