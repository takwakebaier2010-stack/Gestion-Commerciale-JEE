<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<%
    Statistiques s = (Statistiques) request.getAttribute("stats");
    List<Commande> dernieres = (List<Commande>) request.getAttribute("dernieres");
%>

<div class="card">
    <h2>Bonjour <%= Util.h(uCourant.getPrenom()) %></h2>
    <p style="margin-top:0">Voici le parcours d'une vente dans l'application :</p>
    <div class="parcours">
        <span class="etape"><b>1</b> Commande</span><span class="fleche">›</span>
        <span class="etape"><b>2</b> Livraison</span><span class="fleche">›</span>
        <span class="etape"><b>3</b> Facture</span><span class="fleche">›</span>
        <span class="etape"><b>4</b> Règlement</span><span class="fleche">›</span>
        <span class="etape"><b>5</b> Suivi</span>
    </div>
    <div class="actions" style="margin-top:16px">
        <% if (Droits.autorise(uCourant, "commandes", true)) { %>
            <a class="btn" href="<%= ctx %>/commandes?action=nouveau">Nouvelle commande</a>
        <% } %>
        <% if (Droits.autorise(uCourant, "livraisons", true)) { %>
            <a class="btn btn-clair" href="<%= ctx %>/commandes?statut=VALIDEE">Commandes à livrer</a>
        <% } %>
        <% if (Droits.autorise(uCourant, "factures", true)) { %>
            <a class="btn btn-clair" href="<%= ctx %>/factures?statut=NON_REGLEE">Factures à régler</a>
        <% } %>
    </div>
</div>

<div class="stats">
    <div class="stat">
        <div class="valeur"><%= s.getNbCommandes() %></div>
        <div class="libelle">Commandes en cours ou terminées</div>
        <div class="detail"><%= s.getNbCommandesALivrer() %> à livrer</div>
    </div>
    <div class="stat">
        <div class="valeur"><%= Util.money(s.getMontantVentes()) %> DT</div>
        <div class="libelle">Montant des ventes facturées (TTC)</div>
    </div>
    <div class="stat">
        <div class="valeur"><%= s.getNbFacturesNonReglees() %></div>
        <div class="libelle">Factures non réglées</div>
        <div class="detail">Reste à encaisser : <%= Util.money(s.getResteAPayer()) %> DT</div>
    </div>
    <div class="stat">
        <div class="valeur"><%= s.getNbReglements() %></div>
        <div class="libelle">Règlements enregistrés</div>
        <div class="detail">Total encaissé : <%= Util.money(s.getMontantReglements()) %> DT</div>
    </div>
</div>

<div class="card">
    <div class="card-titre">
        <h2>Dernières commandes</h2>
        <a href="<%= ctx %>/commandes">Voir toutes les commandes</a>
    </div>
    <div class="tableau">
    <table>
        <thead><tr><th>Numéro</th><th>Date</th><th>Client</th><th>Statut</th><th class="nombre">Total TTC</th></tr></thead>
        <tbody>
        <% if (dernieres.isEmpty()) { %>
            <tr><td colspan="5" class="vide">Aucune commande pour le moment.</td></tr>
        <% } %>
        <% for (Commande c : dernieres) { %>
            <tr>
                <td><a href="<%= ctx %>/commandes?action=detail&id=<%= c.getIdCommande() %>"><%= Util.h(c.getNumero()) %></a></td>
                <td><%= Util.date(c.getDateCommande()) %></td>
                <td><%= Util.h(c.getClientNom()) %></td>
                <td><%= Util.badge(c.getStatut()) %></td>
                <td class="nombre"><%= Util.money(c.getMontantTtc()) %> DT</td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
