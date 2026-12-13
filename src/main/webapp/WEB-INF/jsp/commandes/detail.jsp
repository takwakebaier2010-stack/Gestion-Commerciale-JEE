<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<jsp:useBean id="commande" class="tn.isgt.model.Commande" scope="request" />
<%
    List<Produit> produits = (List<Produit>) request.getAttribute("produits");
    List<BonLivraison> bons = (List<BonLivraison>) request.getAttribute("bons");
    List<Facture> factures = (List<Facture>) request.getAttribute("factures");

    String statut = commande.getStatut();
    boolean brouillon = statut.equals("BROUILLON");
    boolean livrable = statut.equals("VALIDEE") || statut.equals("PARTIELLEMENT_LIVREE");
    boolean peutCommander = Droits.autorise(uCourant, "commandes", true);
    boolean peutLivrer = Droits.autorise(uCourant, "livraisons", true);
    boolean peutFacturer = Droits.autorise(uCourant, "factures", true);
    int id = commande.getIdCommande();
%>

<div class="card">
    <div class="card-titre">
        <h2><%= Util.h(commande.getNumero()) %> <%= Util.badge(statut) %></h2>
        <div class="actions no-print">
            <a class="btn btn-clair" href="<%= ctx %>/commandes">Retour à la liste</a>
            <% if (peutCommander && brouillon) { %>
                <form method="post" action="<%= ctx %>/commandes">
                    <input type="hidden" name="action" value="valider"><input type="hidden" name="id" value="<%= id %>">
                    <button type="submit" class="btn">Valider la commande</button>
                </form>
                <form method="post" action="<%= ctx %>/commandes" onsubmit="return confirm('Supprimer ce brouillon ?');">
                    <input type="hidden" name="action" value="supprimer"><input type="hidden" name="id" value="<%= id %>">
                    <button type="submit" class="btn btn-danger">Supprimer le brouillon</button>
                </form>
            <% } %>
            <% if (peutCommander && (brouillon || statut.equals("VALIDEE"))) { %>
                <% if (!brouillon) { %>
                <form method="post" action="<%= ctx %>/commandes" onsubmit="return confirm('Annuler cette commande ?');">
                    <input type="hidden" name="action" value="annuler"><input type="hidden" name="id" value="<%= id %>">
                    <button type="submit" class="btn btn-danger">Annuler la commande</button>
                </form>
                <% } %>
            <% } %>
            <% if (peutLivrer && livrable) { %>
                <a class="btn" href="<%= ctx %>/livraisons?action=nouveau&commande=<%= id %>">Créer un bon de livraison</a>
            <% } %>
            <% if (peutFacturer && commande.getResteAFacturer() > 0) { %>
                <a class="btn" href="<%= ctx %>/factures?action=nouveau&commande=<%= id %>">Créer une facture</a>
            <% } %>
        </div>
    </div>
    <div class="infos">
        <div><div class="etiquette">Client</div><div class="valeur"><a href="<%= ctx %>/clients?action=detail&id=<%= commande.getIdClient() %>"><%= Util.h(commande.getClientNom()) %></a></div></div>
        <div><div class="etiquette">Date</div><div class="valeur"><%= Util.date(commande.getDateCommande()) %></div></div>
        <div><div class="etiquette">Saisie par</div><div class="valeur"><%= Util.h(commande.getUtilisateurNom()) %></div></div>
    </div>
</div>

<% if (!brouillon && !statut.equals("ANNULEE")) { %>
<div class="card">
    <h2>Suivi de la commande</h2>
    <div class="suivi">
        <div><div class="etiquette">Reste à livrer</div><div class="valeur"><%= commande.getResteALivrer() %> article(s)</div></div>
        <div><div class="etiquette">Reste à facturer</div><div class="valeur"><%= commande.getResteAFacturer() %> article(s)</div></div>
        <div><div class="etiquette">Reste à payer</div><div class="valeur"><%= Util.money(commande.getResteAPayer()) %> DT</div></div>
    </div>
</div>
<% } %>

<div class="card">
    <h2>Lignes de la commande</h2>
    <div class="tableau">
    <table>
        <thead>
            <tr><th>Référence</th><th>Désignation</th><th class="nombre">Quantité</th><th class="nombre">Prix HT</th><th class="nombre">TVA</th>
                <th class="nombre">Total HT</th>
                <% if (!brouillon) { %><th class="nombre">Livré</th><th class="nombre">Reste</th><% } %>
                <% if (brouillon && peutCommander) { %><th></th><% } %></tr>
        </thead>
        <tbody>
        <% if (commande.getLignes().isEmpty()) { %>
            <tr><td colspan="9" class="vide">Cette commande ne contient aucun produit pour le moment.</td></tr>
        <% } %>
        <% for (LigneCommande l : commande.getLignes()) { %>
            <tr>
                <td><%= Util.h(l.getReference()) %></td>
                <td><%= Util.h(l.getDesignation()) %></td>
                <td class="nombre">
                    <% if (brouillon && peutCommander) { %>
                    <form method="post" action="<%= ctx %>/commandes">
                        <input type="hidden" name="action" value="majLigne">
                        <input type="hidden" name="id" value="<%= id %>">
                        <input type="hidden" name="idLigne" value="<%= l.getIdLigne() %>">
                        <input type="number" name="quantite" value="<%= l.getQuantite() %>" aria-label="Quantité">
                        <button type="submit" class="btn btn-clair btn-petit">OK</button>
                    </form>
                    <% } else { %><%= l.getQuantite() %><% } %>
                </td>
                <td class="nombre"><%= Util.money(l.getPrixUnitaireHt()) %></td>
                <td class="nombre"><%= l.getTauxTva().stripTrailingZeros().toPlainString() %> %</td>
                <td class="nombre"><%= Util.money(l.getMontantHt()) %></td>
                <% if (!brouillon) { %>
                    <td class="nombre"><%= l.getQuantiteLivree() %></td>
                    <td class="nombre"><%= l.getResteALivrer() %></td>
                <% } %>
                <% if (brouillon && peutCommander) { %>
                <td class="nombre">
                    <form method="post" action="<%= ctx %>/commandes">
                        <input type="hidden" name="action" value="supprimerLigne">
                        <input type="hidden" name="id" value="<%= id %>">
                        <input type="hidden" name="idLigne" value="<%= l.getIdLigne() %>">
                        <button type="submit" class="btn btn-danger btn-petit">Retirer</button>
                    </form>
                </td>
                <% } %>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>

    <div class="totaux">
        <div><span>Total HT</span><span><%= Util.money(commande.getMontantHt()) %> DT</span></div>
        <div><span>TVA</span><span><%= Util.money(commande.getMontantTva()) %> DT</span></div>
        <div class="ttc"><span>Total TTC</span><span><%= Util.money(commande.getMontantTtc()) %> DT</span></div>
    </div>
</div>

<% if (brouillon && peutCommander) { %>
<div class="card">
    <h2>Ajouter un produit</h2>
    <form method="post" action="<%= ctx %>/commandes">
        <input type="hidden" name="action" value="ajouterLigne">
        <input type="hidden" name="id" value="<%= id %>">
        <div class="filtres">
            <div style="flex:2">
                <label for="idProduit">Produit</label>
                <select id="idProduit" name="idProduit" required>
                    <option value="">-- Choisir un produit --</option>
                    <% for (Produit p : produits) { %>
                        <option value="<%= p.getIdProduit() %>"><%= Util.h(p.getReference()) %> - <%= Util.h(p.getDesignation()) %> (<%= Util.money(p.getPrixHt()) %> DT, stock : <%= p.getQuantiteStock() %>)</option>
                    <% } %>
                </select>
            </div>
            <div>
                <label for="quantite">Quantité</label>
                <input type="number" id="quantite" name="quantite" value="1" required>
            </div>
            <div>
                <label for="prix">Prix HT (facultatif)</label>
                <input type="text" id="prix" name="prix" placeholder="Prix du produit">
            </div>
            <button type="submit" class="btn">Ajouter</button>
        </div>
        <div class="aide">Le prix est enregistré dans la ligne : il ne changera pas si le prix du produit change plus tard.</div>
    </form>
</div>
<% } %>

<% if (!brouillon) { %>
<div class="card">
    <h2>Documents liés</h2>
    <div class="tableau">
    <table>
        <thead><tr><th>Document</th><th>Numéro</th><th>Date</th><th>Statut</th><th class="nombre">Montant TTC</th></tr></thead>
        <tbody>
        <% if (bons.isEmpty() && factures.isEmpty()) { %><tr><td colspan="5" class="vide">Aucun bon de livraison ni facture pour le moment.</td></tr><% } %>
        <% for (BonLivraison b : bons) { %>
            <tr>
                <td>Bon de livraison</td>
                <td><a href="<%= ctx %>/livraisons?action=detail&id=<%= b.getIdBl() %>"><%= Util.h(b.getNumero()) %></a></td>
                <td><%= Util.date(b.getDateBl()) %></td>
                <td><%= Util.badge(b.getStatut()) %></td>
                <td class="nombre">-</td>
            </tr>
        <% } %>
        <% for (Facture f : factures) { %>
            <tr>
                <td>Facture</td>
                <td><a href="<%= ctx %>/factures?action=detail&id=<%= f.getIdFacture() %>"><%= Util.h(f.getNumero()) %></a></td>
                <td><%= Util.date(f.getDateFacture()) %></td>
                <td><%= Util.badge(f.getStatut()) %></td>
                <td class="nombre"><%= Util.money(f.getMontantTtc()) %> DT</td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>
<% } %>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
