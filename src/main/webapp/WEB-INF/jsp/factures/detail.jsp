<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<jsp:useBean id="facture" class="tn.isgt.model.Facture" scope="request" />
<%
    String dateJour = (String) request.getAttribute("dateJour");
    String statut = facture.getStatut();
    boolean annulee = statut.equals("ANNULEE");
    boolean peutGerer = Droits.autorise(uCourant, "factures", true);
    BigDecimal reste = facture.getResteAPayer();
%>

<div class="card">
    <div class="card-titre">
        <h2>Facture <%= Util.h(facture.getNumero()) %> <%= Util.badge(statut) %></h2>
        <div class="actions no-print">
            <a class="btn btn-clair" href="<%= ctx %>/factures">Retour à la liste</a>
            <button type="button" class="btn btn-clair" onclick="window.print()">Imprimer</button>
            <% if (peutGerer && !annulee && facture.getReglements().isEmpty()) { %>
            <form method="post" action="<%= ctx %>/factures" onsubmit="return confirm('Annuler cette facture ?');">
                <input type="hidden" name="action" value="annuler"><input type="hidden" name="id" value="<%= facture.getIdFacture() %>">
                <button type="submit" class="btn btn-danger">Annuler la facture</button>
            </form>
            <% } %>
        </div>
    </div>
    <div class="infos">
        <div><div class="etiquette">Client</div><div class="valeur"><a href="<%= ctx %>/clients?action=detail&id=<%= facture.getIdClient() %>"><%= Util.h(facture.getClientNom()) %></a></div></div>
        <div><div class="etiquette">Date</div><div class="valeur"><%= Util.date(facture.getDateFacture()) %></div></div>
        <div><div class="etiquette">Commande</div><div class="valeur"><a href="<%= ctx %>/commandes?action=detail&id=<%= facture.getIdCommande() %>"><%= Util.h(facture.getCommandeNumero()) %></a></div></div>
    </div>
</div>

<div class="card">
    <h2>Détail de la facture</h2>
    <div class="tableau">
    <table>
        <thead><tr><th>BL</th><th>Référence</th><th>Désignation</th><th class="nombre">Quantité</th><th class="nombre">Prix HT</th><th class="nombre">TVA</th><th class="nombre">Total HT</th></tr></thead>
        <tbody>
        <% for (LigneFacture l : facture.getLignes()) { %>
            <tr>
                <td><%= Util.h(l.getBlNumero()) %></td>
                <td><%= Util.h(l.getReference()) %></td>
                <td><%= Util.h(l.getDesignation()) %></td>
                <td class="nombre"><%= l.getQuantiteFacturee() %></td>
                <td class="nombre"><%= Util.money(l.getPrixUnitaireHt()) %></td>
                <td class="nombre"><%= l.getTauxTva().stripTrailingZeros().toPlainString() %> %</td>
                <td class="nombre"><%= Util.money(l.getMontantHt()) %></td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
    <div class="totaux">
        <div><span>Total HT</span><span><%= Util.money(facture.getMontantHt()) %> DT</span></div>
        <div><span>TVA</span><span><%= Util.money(facture.getMontantTva()) %> DT</span></div>
        <div class="ttc"><span>Total TTC</span><span><%= Util.money(facture.getMontantTtc()) %> DT</span></div>
        <% if (!annulee) { %>
        <div><span>Déjà réglé</span><span><%= Util.money(facture.getTotalRegle()) %> DT</span></div>
        <div style="font-weight:700"><span>Reste à payer</span><span><%= Util.money(reste) %> DT</span></div>
        <% } %>
    </div>
</div>

<div class="card">
    <h2>Règlements</h2>
    <div class="tableau">
    <table>
        <thead><tr><th>Date</th><th>Mode</th><th>Référence</th><th class="nombre">Montant</th></tr></thead>
        <tbody>
        <% if (facture.getReglements().isEmpty()) { %><tr><td colspan="4" class="vide">Aucun règlement enregistré.</td></tr><% } %>
        <% for (Reglement r : facture.getReglements()) { %>
            <tr>
                <td><%= Util.date(r.getDateReglement()) %></td>
                <td><%= Util.libelleMode(r.getModeReglement()) %></td>
                <td><%= Util.h(r.getReference()) %></td>
                <td class="nombre"><%= Util.money(r.getMontant()) %> DT</td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>

<% if (peutGerer && !annulee && reste.signum() > 0) { %>
<div class="card no-print">
    <h2>Enregistrer un règlement</h2>
    <form method="post" action="<%= ctx %>/factures">
        <input type="hidden" name="action" value="reglement">
        <input type="hidden" name="id" value="<%= facture.getIdFacture() %>">
        <div class="grille">
            <div>
                <label for="date">Date *</label>
                <input type="date" id="date" name="date" value="<%= dateJour %>" required>
            </div>
            <div>
                <label for="montant">Montant (DT) *</label>
                <input type="text" id="montant" name="montant" value="<%= reste.toPlainString() %>" required>
                <div class="aide">Maximum : <%= Util.money(reste) %> DT</div>
            </div>
            <div>
                <label for="mode">Mode de règlement *</label>
                <select id="mode" name="mode" required>
                    <option value="ESPECES">Espèces</option>
                    <option value="VIREMENT">Virement</option>
                    <option value="CHEQUE">Chèque</option>
                    <option value="AUTRE">Autre</option>
                </select>
            </div>
            <div>
                <label for="reference">Référence (n° de chèque, virement...)</label>
                <input type="text" id="reference" name="reference" maxlength="50">
            </div>
        </div>
        <div class="actions" style="margin-top:18px">
            <button type="submit" class="btn">Enregistrer le règlement</button>
        </div>
    </form>
</div>
<% } %>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
