<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<%
    Client c = (Client) request.getAttribute("client");
    List<Commande> commandes = (List<Commande>) request.getAttribute("commandes");
    List<Facture> factures = (List<Facture>) request.getAttribute("factures");
    boolean peutModifier = Droits.autorise(uCourant, "clients", true);
%>

<div class="card">
    <div class="card-titre">
        <h2><%= Util.h(c.getRaisonSociale()) %> <%= c.isActif() ? "" : "<span class=\"badge gris\">Désactivé</span>" %></h2>
        <div class="actions">
            <a class="btn btn-clair" href="<%= ctx %>/clients">Retour à la liste</a>
            <% if (peutModifier) { %>
                <a class="btn btn-clair" href="<%= ctx %>/clients?action=modifier&id=<%= c.getIdClient() %>">Modifier</a>
                <% if (c.isActif()) { %>
                <form method="post" action="<%= ctx %>/clients">
                    <input type="hidden" name="action" value="desactiver"><input type="hidden" name="id" value="<%= c.getIdClient() %>">
                    <button class="btn btn-clair" type="submit">Désactiver</button>
                </form>
                <% } else { %>
                <form method="post" action="<%= ctx %>/clients">
                    <input type="hidden" name="action" value="activer"><input type="hidden" name="id" value="<%= c.getIdClient() %>">
                    <button class="btn btn-clair" type="submit">Réactiver</button>
                </form>
                <% } %>
                <form method="post" action="<%= ctx %>/clients" onsubmit="return confirm('Supprimer définitivement ce client ?');">
                    <input type="hidden" name="action" value="supprimer"><input type="hidden" name="id" value="<%= c.getIdClient() %>">
                    <button class="btn btn-danger" type="submit">Supprimer</button>
                </form>
            <% } %>
        </div>
    </div>
    <div class="infos">
        <div><div class="etiquette">Adresse</div><div class="valeur"><%= Util.h(c.getAdresse()) %>&nbsp;</div></div>
        <div><div class="etiquette">Téléphone</div><div class="valeur"><%= Util.h(c.getTelephone()) %>&nbsp;</div></div>
        <div><div class="etiquette">Email</div><div class="valeur"><%= Util.h(c.getEmail()) %>&nbsp;</div></div>
        <div><div class="etiquette">Identifiant fiscal</div><div class="valeur"><%= Util.h(c.getIdentifiantFiscal()) %>&nbsp;</div></div>
    </div>
</div>

<div class="card">
    <div class="card-titre">
        <h2>Commandes du client</h2>
        <% if (Droits.autorise(uCourant, "commandes", true) && c.isActif()) { %>
            <a class="btn btn-petit" href="<%= ctx %>/commandes?action=nouveau">Nouvelle commande</a>
        <% } %>
    </div>
    <div class="tableau">
    <table>
        <thead><tr><th>Numéro</th><th>Date</th><th>Statut</th><th class="nombre">Total TTC</th></tr></thead>
        <tbody>
        <% if (commandes.isEmpty()) { %><tr><td colspan="4" class="vide">Aucune commande.</td></tr><% } %>
        <% for (Commande cmd : commandes) { %>
            <tr>
                <td><a href="<%= ctx %>/commandes?action=detail&id=<%= cmd.getIdCommande() %>"><%= Util.h(cmd.getNumero()) %></a></td>
                <td><%= Util.date(cmd.getDateCommande()) %></td>
                <td><%= Util.badge(cmd.getStatut()) %></td>
                <td class="nombre"><%= Util.money(cmd.getMontantTtc()) %> DT</td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>

<div class="card">
    <h2>Factures du client</h2>
    <div class="tableau">
    <table>
        <thead><tr><th>Numéro</th><th>Date</th><th>Statut</th><th class="nombre">Total TTC</th><th class="nombre">Reste à payer</th></tr></thead>
        <tbody>
        <% if (factures.isEmpty()) { %><tr><td colspan="5" class="vide">Aucune facture.</td></tr><% } %>
        <% for (Facture f : factures) { %>
            <tr>
                <td><a href="<%= ctx %>/factures?action=detail&id=<%= f.getIdFacture() %>"><%= Util.h(f.getNumero()) %></a></td>
                <td><%= Util.date(f.getDateFacture()) %></td>
                <td><%= Util.badge(f.getStatut()) %></td>
                <td class="nombre"><%= Util.money(f.getMontantTtc()) %> DT</td>
                <td class="nombre"><%= f.getStatut().equals("ANNULEE") ? "-" : Util.money(f.getResteAPayer()) + " DT" %></td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
