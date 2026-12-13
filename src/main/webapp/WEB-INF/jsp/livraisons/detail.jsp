<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<jsp:useBean id="bl" class="tn.isgt.model.BonLivraison" scope="request" />

<div class="card">
    <div class="card-titre">
        <h2><%= Util.h(bl.getNumero()) %> <%= Util.badge(bl.getStatut()) %></h2>
        <div class="actions no-print">
            <a class="btn btn-clair" href="<%= ctx %>/livraisons">Retour à la liste</a>
            <button type="button" class="btn btn-clair" onclick="window.print()">Imprimer</button>
            <% if (bl.getStatut().equals("EMIS") && Droits.autorise(uCourant, "livraisons", true)) { %>
            <form method="post" action="<%= ctx %>/livraisons" onsubmit="return confirm('Annuler ce bon de livraison ? Le stock sera remis.');">
                <input type="hidden" name="action" value="annuler"><input type="hidden" name="id" value="<%= bl.getIdBl() %>">
                <button type="submit" class="btn btn-danger">Annuler le BL</button>
            </form>
            <% } %>
        </div>
    </div>
    <div class="infos">
        <div><div class="etiquette">Client</div><div class="valeur"><%= Util.h(bl.getClientNom()) %></div></div>
        <div><div class="etiquette">Date</div><div class="valeur"><%= Util.date(bl.getDateBl()) %></div></div>
        <div><div class="etiquette">Commande</div><div class="valeur"><a href="<%= ctx %>/commandes?action=detail&id=<%= bl.getIdCommande() %>"><%= Util.h(bl.getCommandeNumero()) %></a></div></div>
    </div>
</div>

<div class="card">
    <h2>Lignes livrées</h2>
    <div class="tableau">
    <table>
        <thead><tr><th>Référence</th><th>Désignation</th><th class="nombre">Quantité commandée</th><th class="nombre">Quantité livrée</th></tr></thead>
        <tbody>
        <% for (LigneBL l : bl.getLignes()) { %>
            <tr>
                <td><%= Util.h(l.getReference()) %></td>
                <td><%= Util.h(l.getDesignation()) %></td>
                <td class="nombre"><%= l.getQuantiteCommandee() %></td>
                <td class="nombre"><%= l.getQuantiteLivree() %></td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
