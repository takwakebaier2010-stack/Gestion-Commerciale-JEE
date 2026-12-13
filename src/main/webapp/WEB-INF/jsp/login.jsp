<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="tn.isgt.util.Util" %>
<%
    String ctx = request.getContextPath();
    String message = (String) request.getAttribute("message");
    String email = (String) request.getAttribute("email");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Connexion - Gestion de Magasin</title>
    <style>
* { box-sizing: border-box; }

body.lg-page {
    margin: 0;
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 24px;
    position: relative;
    overflow: hidden;
    font-family: "Segoe UI", Roboto, Arial, sans-serif;
    background: radial-gradient(ellipse at 50% 55%, #2F5D4E 0%, #23463B 55%, #1A352C 100%);
}

/* ----- formes décoratives du fond ----- */
.lg-blob { position: absolute; border-radius: 50%; pointer-events: none; }
.lg-blob.b1 {
    width: 760px; height: 760px; left: -470px; top: -520px;
    background: linear-gradient(140deg, #4C8672 0%, #2F5D4E 70%);
    opacity: .85;
}
.lg-blob.b2 {
    width: 900px; height: 900px; left: -300px; top: -700px;
    background: linear-gradient(140deg, #2F5D4E, #23463B);
    opacity: .7;
}
.lg-blob.b3 {
    width: 700px; height: 700px; right: -360px; bottom: -380px;
    background: linear-gradient(200deg, #4C8672 0%, #2F5D4E 70%);
    opacity: .85;
}
.lg-blob.b4 {
    width: 900px; height: 500px; right: -200px; bottom: -330px;
    background: linear-gradient(200deg, #3F7261, #23463B);
    opacity: .7;
}

/* ----- carte en verre ----- */
.lg-card {
    position: relative;
    z-index: 2;
    width: 100%;
    max-width: 640px;
    padding: 44px 54px 36px;
    border-radius: 40px;
    background: linear-gradient(145deg, rgba(255,255,255,.26), rgba(255,255,255,.06) 55%, rgba(255,255,255,.10));
    border: 2px solid rgba(255,255,255,.28);
    -webkit-backdrop-filter: blur(18px);
    backdrop-filter: blur(18px);
    box-shadow: 0 30px 70px rgba(0,0,0,.30), inset 0 1px 0 rgba(255,255,255,.30);
    text-align: center;
}

.lg-logo { width: 96px; height: 96px; margin: 0 auto 6px; display: block; }
.lg-logo path:last-child { fill: #8CC7BC; }   /* petite feuille */

.lg-titre {
    margin: 0;
    font-size: clamp(28px, 6vw, 46px);
    font-weight: 700;
    color: #fff;
    letter-spacing: .3px;
}
.lg-titre span { color: #8CC7BC; }

.lg-trait {
    height: 1px;
    margin: 20px 10px 26px;
    background: linear-gradient(90deg, transparent, rgba(255,255,255,.45), transparent);
}

/* ----- message d'erreur ----- */
.lg-erreur {
    margin: 0 0 16px;
    padding: 11px 18px;
    border-radius: 18px;
    background: rgba(255, 255, 255, .15);
    border: 1px solid rgba(255, 255, 255, .35);
    color: #FFD9D4;
    font-size: 14.5px;
    text-align: left;
}

/* ----- champs ----- */
.lg-champ {
    position: relative;
    display: flex;
    align-items: center;
    height: 62px;
    margin-bottom: 18px;
    padding: 0 22px;
    background: #fff;
    border-radius: 40px;
    box-shadow: 0 6px 18px rgba(0,0,0,.14);
    border: 2px solid transparent;
    transition: border-color .15s;
}
.lg-champ:focus-within { border-color: #8CC7BC; }
.lg-champ > svg { width: 26px; height: 26px; flex: none; stroke: #2F5D4E; }
.lg-champ circle[fill] { fill: #2F5D4E; }   /* point du cadenas */
.lg-champ input {
    flex: 1;
    min-width: 0;
    height: 100%;
    margin-left: 16px;
    border: 0;
    outline: 0;
    background: transparent;
    font-size: 18px;
    font-family: inherit;
    color: #22332D;
}
.lg-champ input::placeholder { color: #62756E; }

.lg-oeil {
    flex: none;
    width: 34px; height: 34px;
    padding: 0;
    border: 0;
    background: transparent;
    cursor: pointer;
    display: flex; align-items: center; justify-content: center;
}
.lg-oeil svg { width: 26px; height: 26px; stroke: #62756E; }
.lg-oeil .ouvert { display: none; }
.lg-oeil.visible .ouvert { display: block; }
.lg-oeil.visible .ferme { display: none; }

/* ----- bouton ----- */
.lg-bouton {
    width: 100%;
    height: 64px;
    margin-top: 6px;
    border: 1px solid rgba(255,255,255,.25);
    border-radius: 40px;
    background: linear-gradient(180deg, #5A9884 0%, #3F7261 55%, #2F5D4E 100%);
    color: #fff;
    font-size: 21px;
    font-weight: 700;
    font-family: inherit;
    cursor: pointer;
    display: flex; align-items: center; justify-content: center; gap: 14px;
    box-shadow: 0 10px 24px rgba(0,0,0,.25), inset 0 1px 0 rgba(255,255,255,.35);
    transition: transform .1s, filter .15s;
}
.lg-bouton:hover { filter: brightness(1.1); }
.lg-bouton:active { transform: translateY(1px); }
.lg-bouton svg { width: 28px; height: 28px; stroke: #fff; }

/* ----- phrase du bas ----- */
.lg-slogan {
    display: flex; align-items: center; gap: 18px;
    margin: 26px 8px 0;
    color: #fff;
    font-style: italic;
    font-size: 19px;
}
.lg-slogan::before, .lg-slogan::after {
    content: ""; flex: 1; height: 1px; background: rgba(255,255,255,.35);
}

@media (max-width: 520px) {
    .lg-card { padding: 34px 24px 28px; border-radius: 30px; }
    .lg-champ { height: 56px; }
    .lg-champ input { font-size: 16px; }
    .lg-bouton { height: 58px; font-size: 18px; }
    .lg-slogan { font-size: 16px; }
}
    </style>
</head>
<body class="lg-page">
    <div class="lg-blob b2"></div>
    <div class="lg-blob b1"></div>
    <div class="lg-blob b4"></div>
    <div class="lg-blob b3"></div>

    <div class="lg-card">
        <!-- logo : sac de courses -->
        <svg class="lg-logo" viewBox="0 0 100 100" fill="none" stroke="#fff" stroke-width="4.5" stroke-linecap="round" stroke-linejoin="round">
            <path d="M33 38 L30 84 Q30 88 34 88 L68 88 Q72 88 72 84 L69 38 Z"/>
            <path d="M42 38 V30 Q42 18 51 18 Q60 18 60 30 V38"/>
            <path d="M18 66 Q36 62 44 50 Q34 70 18 66 Z" fill="#7cf0a0" stroke="none"/>
        </svg>

        <h1 class="lg-titre">Gestion de <span>Magasin</span></h1>
        <div class="lg-trait"></div>

        <% if (message != null) { %>
            <div class="lg-erreur"><%= Util.h(message) %></div>
        <% } %>

        <form action="<%= ctx %>/login" method="post" autocomplete="on">
            <!-- Le champ s'appelle toujours "email" pour ne pas toucher au servlet -->
            <div class="lg-champ">
                <svg viewBox="0 0 24 24" fill="none" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="12" cy="8" r="4"/><path d="M4 21c0-4.4 3.6-7 8-7s8 2.6 8 7"/>
                </svg>
                <input type="text" id="email" name="email" placeholder="Nom d’utilisateur"
                       value="<%= Util.h(email) %>" required autofocus autocomplete="username">
            </div>

            <div class="lg-champ">
                <svg viewBox="0 0 24 24" fill="none" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <rect x="4" y="10" width="16" height="11" rx="2.5"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/>
                    <circle cx="12" cy="15.5" r="1" fill="#0a7a35"/>
                </svg>
                <input type="password" id="motDePasse" name="motDePasse" placeholder="Mot de passe"
                       required autocomplete="current-password">
                <button type="button" class="lg-oeil" id="oeil" aria-label="Afficher le mot de passe">
                    <!-- oeil barré (mot de passe caché) -->
                    <svg class="ferme" viewBox="0 0 24 24" fill="none" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/><path d="M3 3l18 18"/>
                    </svg>
                    <!-- oeil ouvert (mot de passe visible) -->
                    <svg class="ouvert" viewBox="0 0 24 24" fill="none" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/>
                    </svg>
                </button>
            </div>

            <button type="submit" class="lg-bouton">
                <svg viewBox="0 0 24 24" fill="none" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M14 4h4a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-4"/><path d="M3 12h11"/><path d="M10 8l4 4-4 4"/>
                </svg>
                Se connecter
            </button>
        </form>

        <div class="lg-slogan">Votre gestion, notre priorité</div>
    </div>

    <script>
        (function () {
            var oeil = document.getElementById('oeil');
            var champ = document.getElementById('motDePasse');
            oeil.addEventListener('click', function () {
                var cache = champ.type === 'password';
                champ.type = cache ? 'text' : 'password';
                oeil.classList.toggle('visible', cache);
            });
        })();
    </script>
</body>
</html>
