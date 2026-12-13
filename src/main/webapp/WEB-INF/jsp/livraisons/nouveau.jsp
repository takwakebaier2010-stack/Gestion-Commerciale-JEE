<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<% Commande commande = (Commande) request.getAttribute("commande"); %>

<div class="card">
    <div class="infos">
        <div><div class="etiquette">Commande</div><div class="valeur"><a href="<%= ctx %>/commandes?action=detail&id=<%= commande.getIdCommande() %>"><%= Util.h(commande.getNumero()) %></a></div></div>
        <div><div class="etiquette">Client</div><div class="valeur"><%= Util.h(commande.getClientNom()) %></div></div>
        <div><div class="etiquette">Statut</div><div class="valeur"><%= Util.badge(commande.getStatut()) %></div></div>
    </div>
</div>

<div class="card">
    <h2>Quantités à livrer maintenant</h2>
    <p class="aide" style="margin-top:0">Vous pouvez livrer moins que le reste à livrer (livraison partielle). Laissez 0 pour ne rien livrer d'une ligne.</p>
    <form method="post" action="<%= ctx %>/livraisons">
        <input type="hidden" name="action" value="creer">
        <input type="hidden" name="idCommande" value="<%= commande.getIdCommande() %>">
        <div class="tableau">
        <table>
            <thead><tr><th>Référence</th><th>Désignation</th><th class="nombre">Commandé</th><th class="nombre">Déjà livré</th><th class="nombre">Reste à livrer</th><th class="nombre">En stock</th><th>À livrer maintenant</th></tr></thead>
            <tbody>
            <% for (LigneCommande l : commande.getLignes()) {
                   int propose = Math.max(0, Math.min(l.getResteALivrer(), l.getStock()));
            %>
                <tr>
                    <td><%= Util.h(l.getReference()) %></td>
                    <td><%= Util.h(l.getDesignation()) %></td>
                    <td class="nombre"><%= l.getQuantite() %></td>
                    <td class="nombre"><%= l.getQuantiteLivree() %></td>
                    <td class="nombre"><%= l.getResteALivrer() %></td>
                    <td class="nombre"><%= l.getStock() %></td>
                    <td><input type="number" name="qte_<%= l.getIdLigne() %>" value="<%= propose %>" aria-label="Quantité à livrer pour <%= Util.h(l.getDesignation()) %>"></td>
                </tr>
            <% } %>
            </tbody>
        </table>
        </div>
        <div class="actions" style="margin-top:18px">
            <button type="submit" class="btn">Créer le bon de livraison</button>
            <a class="btn btn-clair" href="<%= ctx %>/commandes?action=detail&id=<%= commande.getIdCommande() %>">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
