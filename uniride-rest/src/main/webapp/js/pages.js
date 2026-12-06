/* =====================================================================
   pages.js — une fonction par écran de l'application.
   Chaque page reçoit (racine, params, query) et peut renvoyer une fonction
   de nettoyage (pour arrêter une actualisation périodique en quittant la page).
   ===================================================================== */

const VOITURE_SVG = `<svg class="voiture" viewBox="0 0 220 110" aria-hidden="true">
  <path d="M20 70 Q22 48 48 44 L70 22 Q78 14 92 14 L140 14 Q152 14 160 24 L178 44 Q206 48 206 70 L206 82 L20 82 Z"
        fill="#ff6a4d" stroke="#17122f" stroke-width="5" stroke-linejoin="round"/>
  <path d="M78 26 L94 24 L94 44 L60 44 Z M104 24 L138 24 Q146 24 151 31 L161 44 L104 44 Z"
        fill="#4cc9f0" stroke="#17122f" stroke-width="4" stroke-linejoin="round"/>
  <circle cx="30" cy="62" r="5" fill="#d4ff3f" stroke="#17122f" stroke-width="3"/>
  <g class="roue" style="transform-origin:62px 84px;animation:tourner .6s linear infinite">
    <circle cx="62" cy="84" r="17" fill="#17122f"/><circle cx="62" cy="84" r="7" fill="#fbf7f0"/>
    <rect x="60" y="70" width="4" height="28" fill="#fbf7f0"/></g>
  <g class="roue" style="transform-origin:166px 84px;animation:tourner .6s linear infinite">
    <circle cx="166" cy="84" r="17" fill="#17122f"/><circle cx="166" cy="84" r="7" fill="#fbf7f0"/>
    <rect x="164" y="70" width="4" height="28" fill="#fbf7f0"/></g>
</svg>`;

/* =============================== ACCUEIL =============================== */
async function pageAccueil(racine) {
    const co = Session.connecte;
    racine.innerHTML = `<div class="page">
      <section class="hero">
        <div>
          <span class="puce lime">🎓 100% étudiants vérifiés par l'université</span>
          <h1 style="margin-top:1rem">Ta route vers<br><span class="mot-tournant" id="mot"></span><br>se partage.</h1>
          <p class="accroche">UniRide met en relation les étudiants qui ont une voiture avec ceux qui cherchent un trajet
            pour aller à la fac ou rentrer le week-end. Moins cher, plus fun, plus vert. 🌱</p>
          <div class="ligne">
            ${co ? `<a href="#/trajets" class="btn btn-lime btn-grand">🔎 Trouver un trajet</a>
                    <a href="#/publier" class="btn btn-grand">➕ Publier un trajet</a>`
                 : `<a href="#/inscription" class="btn btn-lime btn-grand">🚀 Créer mon compte</a>
                    <a href="#/connexion" class="btn btn-grand">J'ai déjà un compte</a>`}
          </div>
        </div>
        <div class="hero-scene">
          <span class="soleil"></span><span class="nuage n1"></span><span class="nuage n2"></span>
          <div class="immeubles" style="height:38%">
            <span class="immeuble" style="height:55%"></span><span class="immeuble fac" style="height:100%"></span>
            <span class="immeuble" style="height:70%"></span><span class="immeuble" style="height:45%"></span>
          </div>
          <div class="route"></div>
          ${VOITURE_SVG}
          <span class="bulle-hero h1">🎧 Playlist partagée</span>
          <span class="bulle-hero h2">1,5 DT jusqu'à la FSS</span>
        </div>
      </section>

      <form class="recherche-rapide" id="rapide">
        <div class="champ"><label>Départ</label><select class="input" name="depart"><option>Chargement…</option></select></div>
        <div class="champ"><label>Destination</label><select class="input" name="destination"></select></div>
        <div class="champ"><label>Date</label><input class="input" type="date" name="date" min="${aujourdhui()}"></div>
        <button class="btn btn-violet btn-grand" type="submit">C'est parti →</button>
      </form>

      <div class="stats-bande">
        <div class="carte stat apparait"><div class="nombre" data-compte="trajets">0</div><div>trajets à venir</div></div>
        <div class="carte stat apparait" style="animation-delay:.08s"><div class="nombre" data-compte="places">0</div><div>places libres</div></div>
        <div class="carte stat apparait" style="animation-delay:.16s"><div class="nombre" data-compte="villes">0</div><div>villes desservies</div></div>
        <div class="carte stat apparait" style="animation-delay:.24s"><div class="nombre" data-compte="etabs">0</div><div>établissements</div></div>
      </div>

      <section class="section">
        <div class="section-titre"><div><h2>Prochains départs 🚦</h2><p class="sous-titre">Les trajets les plus proches publiés par la communauté.</p></div>
          <a href="#/trajets" class="btn btn-petit">Voir tout →</a></div>
        <div id="prochains">${squelettes(3)}</div>
      </section>

      <section class="section">
        <h2 style="margin-bottom:2rem">Comment ça marche ?</h2>
        <div class="etapes">
          <div class="carte etape"><div class="emoji">🎓</div><h3>Inscris-toi</h3><p class="sous-titre">Ton numéro d'inscription est vérifié auprès du registre de l'université.</p></div>
          <div class="carte etape"><div class="emoji">🔎</div><h3>Trouve un trajet</h3><p class="sous-titre">Filtre par ville, date et prix. Réserve en un clic.</p></div>
          <div class="carte etape"><div class="emoji">✅</div><h3>Le conducteur accepte</h3><p class="sous-titre">Tu reçois une notification et les places se mettent à jour.</p></div>
          <div class="carte etape"><div class="emoji">💬</div><h3>Discutez</h3><p class="sous-titre">La messagerie privée s'ouvre pour caler le rendez-vous.</p></div>
        </div>
      </section>

      <section class="section">
        <h2 style="margin-bottom:1.4rem">Pourquoi UniRide est différent</h2>
        <div class="atouts">
          <div class="carte atout"><span class="emoji">🛡️</span><h3>Étudiants vérifiés</h3><p class="sous-titre">Chaque compte est validé par le service SOAP de l'université.</p><span class="tag-tech">SOAP · RegistreUniversite</span></div>
          <div class="carte atout"><span class="emoji">💡</span><h3>Prix juste</h3><p class="sous-titre">Un prix conseillé calculé selon la distance et le carburant.</p><span class="tag-tech">SOAP · Tarification</span></div>
          <div class="carte atout"><span class="emoji">💜</span><h3>Entre étudiantes</h3><p class="sous-titre">Les conductrices peuvent réserver leur trajet aux passagères.</p><span class="tag-tech">REST · règle métier</span></div>
          <div class="carte atout"><span class="emoji">🌱</span><h3>Impact CO₂</h3><p class="sous-titre">Suis les kilos de CO₂ économisés grâce au covoiturage.</p><span class="tag-tech">REST · statistiques</span></div>
        </div>
      </section>
    </div>`;

    // Mot qui s'écrit tout seul dans le titre
    const mots = ["la fac", "Tunis", "l'ENIS", "Sousse", "chez toi"];
    let iMot = 0, iLettre = 0, efface = false;
    const motEl = $("#mot");
    const minuterie = setInterval(() => {
        const mot = mots[iMot];
        iLettre += efface ? -1 : 1;
        motEl.textContent = mot.slice(0, iLettre);
        if (!efface && iLettre === mot.length + 6) efface = true;            // petite pause
        if (efface && iLettre <= 1) { efface = false; iMot = (iMot + 1) % mots.length; iLettre = 0; }
    }, 110);

    // Recherche rapide
    const listeVilles = await villes();
    const form = $("#rapide");
    form.depart.innerHTML = optionsVilles(listeVilles, "Sfax", "N'importe où");
    form.destination.innerHTML = optionsVilles(listeVilles, "", "N'importe où");
    form.addEventListener("submit", e => {
        e.preventDefault();
        const q = new URLSearchParams({ depart: form.depart.value, destination: form.destination.value, date: form.date.value });
        location.hash = "#/trajets?" + q.toString();
    });

    // Statistiques + prochains départs
    try {
        const [trajets, etabs] = await Promise.all([API.rechercher({}), API.etablissements().catch(() => [])]);
        compterJusqua($("[data-compte=trajets]"), trajets.length);
        compterJusqua($("[data-compte=places]"), trajets.reduce((s, t) => s + t.placesDisponibles, 0));
        compterJusqua($("[data-compte=villes]"), listeVilles.length);
        compterJusqua($("[data-compte=etabs]"), etabs.length);
        const p = $("#prochains");
        p.innerHTML = trajets.length
            ? `<div class="grille">${trajets.slice(0, 3).map(carteTrajet).join("")}</div>`
            : blocVide("🛣️", "Aucun trajet pour l'instant", "Sois la première personne à publier !", `<a href="#/publier" class="btn btn-lime">Publier</a>`);
        activerLiens(p);
    } catch (e) { toastErreur(e); }

    return () => clearInterval(minuterie);
}

function compterJusqua(el, cible) {
    if (!el) return;
    let n = 0;
    const pas = Math.max(1, Math.ceil(cible / 30));
    const t = setInterval(() => {
        n = Math.min(cible, n + pas);
        el.textContent = n;
        if (n >= cible) clearInterval(t);
    }, 30);
}

/* =============================== CONNEXION =============================== */
function decoAuth(titre, texte, extra = "") {
    return `<div class="auth-deco">
        <span class="cercle" style="width:260px;height:260px;right:-80px;top:-80px"></span>
        <span class="cercle" style="width:160px;height:160px;left:-60px;bottom:-40px"></span>
        <div><span class="grosse-emoji">🚗</span><h2 style="margin-top:1rem">${titre}</h2>
        <p style="opacity:.85;margin-top:.8rem">${texte}</p></div>${extra}</div>`;
}

async function pageConnexion(racine) {
    const comptes = [["Yasmine", "yasmine.bensalah@fss.usf.tn"], ["Ahmed", "ahmed.trabelsi@fss.usf.tn"],
                     ["Mariem", "mariem.gargouri@fss.usf.tn"], ["Omar", "omar.kammoun@enis.tn"]];
    racine.innerHTML = `<div class="page auth-wrap">
      ${decoAuth("Re-bonjour 👋", "Connecte-toi pour retrouver tes trajets, tes demandes et tes messages.",
        `<div class="comptes-demo">🧪 Comptes de démo (mot de passe <code>uniride123</code>) :<br>
          ${comptes.map(([n, m]) => `<button type="button" data-email="${m}">${n}</button>`).join("")}</div>`)}
      <form class="carte pile" id="form-connexion" novalidate>
        <h1>Connexion</h1>
        <div class="erreur-form" id="err"></div>
        <div class="champ"><label for="email">Email universitaire</label>
          <input class="input" id="email" name="email" type="email" placeholder="prenom.nom@fss.usf.tn" autocomplete="username" required></div>
        <div class="champ"><label for="mdp">Mot de passe</label>
          <input class="input" id="mdp" name="motDePasse" type="password" placeholder="••••••••" autocomplete="current-password" required></div>
        <button class="btn btn-lime btn-grand btn-plein" type="submit">Se connecter</button>
        <p class="centre discret">Pas encore de compte ? <a href="#/inscription"><b>Inscris-toi</b></a></p>
      </form></div>`;

    const form = $("#form-connexion");
    $$("[data-email]", racine).forEach(b => b.addEventListener("click", () => {
        form.email.value = b.dataset.email; form.motDePasse.value = "uniride123";
    }));
    form.addEventListener("submit", async e => {
        e.preventDefault();
        $("#err").classList.remove("visible");
        try {
            const rep = await avecChargement(form.querySelector("button[type=submit]"),
                () => API.connexion({ email: form.email.value, motDePasse: form.motDePasse.value }));
            Session.ouvrir(rep);
            toast("succes", `Salut ${rep.etudiant.prenom} !`, "Content de te revoir.");
            App.majNav();
            location.hash = "#/trajets";
        } catch (err) {
            const box = $("#err"); box.textContent = err.message; box.classList.remove("visible"); void box.offsetWidth; box.classList.add("visible");
        }
    });
}

/* =============================== INSCRIPTION =============================== */
async function pageInscription(racine) {
    racine.innerHTML = `<div class="page auth-wrap">
      ${decoAuth("Rejoins la team 🎉", "Ton identité (nom, établissement, niveau) est récupérée automatiquement depuis le registre officiel de l'université : pas de faux profils.",
        `<div class="comptes-demo">🧪 Étudiants de démo non encore inscrits :<br>
          <button type="button" data-num="20230007" data-mail="nour.hammami@fss.usf.tn">Nour (FSS)</button>
          <button type="button" data-num="20240008" data-mail="fedi.jemli@enetcom.usf.tn">Fedi (ENET'Com)</button>
          <button type="button" data-num="20230014" data-mail="lina.charfi@enis.tn">Lina (ENIS)</button><br>
          Cas d'erreur SOAP : <button type="button" data-num="20190010" data-mail="karim.feki@enis.tn">diplômé</button>
          <button type="button" data-num="20230011" data-mail="aziz.sellami@fsegs.usf.tn">suspendu</button></div>`)}
      <form class="carte pile" id="form-insc" novalidate>
        <h1>Inscription</h1>
        <div class="verif-soap"><span class="icone">🛡️</span><span>Vérification en direct auprès du <b>service SOAP RegistreUniversite</b>.</span></div>
        <div class="erreur-form" id="err"></div>
        <div class="form-grille">
          <div class="champ"><label>N° d'inscription</label><input class="input" name="numInscription" inputmode="numeric" maxlength="8" placeholder="8 chiffres" required></div>
          <div class="champ"><label>Téléphone</label><input class="input" name="telephone" placeholder="22 123 456"></div>
          <div class="champ large"><label>Email universitaire</label><input class="input" name="email" type="email" placeholder="prenom.nom@fss.usf.tn" required></div>
          <div class="champ large"><label>Mot de passe</label><input class="input" name="motDePasse" type="password" placeholder="6 caractères minimum" autocomplete="new-password" required></div>
        </div>
        <label class="interrupteur"><input type="checkbox" name="estConducteur"><span class="piste"></span><span><b>J'ai une voiture</b> — je veux aussi proposer des trajets</span></label>
        <div class="champ" id="champ-voiture" style="display:none"><label>Ta voiture</label><input class="input" name="voiture" placeholder="ex. Peugeot 208 rouge"></div>
        <button class="btn btn-lime btn-grand btn-plein" type="submit">Vérifier et créer mon compte</button>
        <p class="centre discret">Déjà inscrit(e) ? <a href="#/connexion"><b>Connecte-toi</b></a></p>
      </form></div>`;

    const form = $("#form-insc");
    form.estConducteur.addEventListener("change", () => {
        $("#champ-voiture").style.display = form.estConducteur.checked ? "flex" : "none";
    });
    $$("[data-num]", racine).forEach(b => b.addEventListener("click", () => {
        form.numInscription.value = b.dataset.num; form.email.value = b.dataset.mail; form.motDePasse.value = "uniride123";
    }));
    form.addEventListener("submit", async e => {
        e.preventDefault();
        $("#err").classList.remove("visible");
        const donnees = {
            numInscription: form.numInscription.value.trim(), email: form.email.value.trim(),
            motDePasse: form.motDePasse.value, telephone: form.telephone.value.trim(),
            estConducteur: form.estConducteur.checked, voiture: form.voiture.value.trim()
        };
        try {
            const rep = await avecChargement(form.querySelector("button[type=submit]"), () => API.inscription(donnees));
            Session.ouvrir(rep);
            confettis();
            toast("succes", `Bienvenue ${rep.etudiant.prenom} !`, `Statut vérifié : ${rep.etudiant.etablissementNom}.`);
            App.majNav();
            location.hash = "#/trajets";
        } catch (err) {
            const box = $("#err"); box.textContent = err.message; void box.offsetWidth; box.classList.add("visible");
        }
    });
}

/* =============================== RECHERCHE =============================== */
async function pageTrajets(racine, params, query) {
    racine.innerHTML = `<div class="page">
      <div class="page-titre"><div><h1>Trouve ton <span class="surligne">trajet</span></h1>
        <p class="sous-titre">Tous les trajets à venir publiés par des étudiants vérifiés.</p></div>
        ${Session.connecte ? `<a href="#/publier" class="btn btn-lime">➕ Publier un trajet</a>` : ""}</div>
      <form class="carte filtres" id="filtres">
        <div class="champ"><label>Départ</label><select class="input" name="depart"></select></div>
        <div class="champ"><label>Destination</label><select class="input" name="destination"></select></div>
        <div class="champ"><label>Date</label><input class="input" type="date" name="date" min="${aujourdhui()}"></div>
        <div class="champ"><label>Prix max (DT)</label><input class="input" type="number" name="prixMax" min="0" step="0.5" placeholder="∞"></div>
        <button class="btn btn-violet" type="submit">Rechercher</button>
      </form>
      <div class="chips" id="chips">
        <button class="chip" data-chip="tout">✨ Tout</button>
        <button class="chip" data-chip="auj">📅 Aujourd'hui</button>
        <button class="chip" data-chip="demain">🌅 Demain</button>
        <button class="chip" data-chip="fac">🎓 Vers Sfax (la fac)</button>
        <button class="chip" data-chip="pascher">💸 Moins de 5 DT</button>
        <button class="chip" data-chip="filles">💜 Entre étudiantes</button>
      </div>
      <p class="discret" id="nb-resultats" style="margin-bottom:1rem"></p>
      <div id="resultats">${squelettes(6)}</div></div>`;

    const form = $("#filtres");
    const liste = await villes();
    form.depart.innerHTML = optionsVilles(liste, query.depart || "", "Toutes");
    form.destination.innerHTML = optionsVilles(liste, query.destination || "", "Toutes");
    form.date.value = query.date || "";
    form.prixMax.value = query.prixMax || "";
    let entreEtudiantes = query.entreEtudiantes === "true";

    async function charger() {
        const filtres = { depart: form.depart.value, destination: form.destination.value, date: form.date.value,
                          prixMax: form.prixMax.value, entreEtudiantes: entreEtudiantes ? "true" : "" };
        $("#resultats").innerHTML = squelettes(3);
        try {
            const trajets = await API.rechercher(filtres);
            $("#nb-resultats").textContent = `${trajets.length} trajet(s) trouvé(s)`;
            $("#resultats").innerHTML = trajets.length
                ? `<div class="grille">${trajets.map(carteTrajet).join("")}</div>`
                : blocVide("🔭", "Aucun trajet ne correspond", "Essaie d'élargir ta recherche ou reviens plus tard.",
                    Session.connecte ? `<a href="#/publier" class="btn btn-lime">Publier ce trajet moi-même</a>` : "");
            activerLiens($("#resultats"));
        } catch (e) {
            $("#resultats").innerHTML = blocVide("😵", "Recherche impossible", e.message);
        }
        $$(".chip", racine).forEach(c => c.classList.toggle("actif", c.dataset.chip === "filles" && entreEtudiantes));
    }

    form.addEventListener("submit", e => { e.preventDefault(); charger(); });
    $("#chips").addEventListener("click", e => {
        const chip = e.target.closest(".chip"); if (!chip) return;
        const d = new Date(); d.setMinutes(d.getMinutes() - d.getTimezoneOffset());
        switch (chip.dataset.chip) {
            case "tout": form.reset(); entreEtudiantes = false; break;
            case "auj": form.date.value = aujourdhui(); break;
            case "demain": d.setDate(d.getDate() + 1); form.date.value = d.toISOString().slice(0, 10); break;
            case "fac": form.destination.value = "Sfax"; form.depart.value = ""; break;
            case "pascher": form.prixMax.value = 5; break;
            case "filles": entreEtudiantes = !entreEtudiantes; break;
        }
        charger();
    });
    charger();
}

/* =============================== DÉTAIL TRAJET =============================== */
async function pageTrajet(racine, params) {
    racine.innerHTML = `<div class="page">${squelettes(2)}</div>`;
    let t;
    try { t = await API.trajet(params[0]); }
    catch (e) { racine.innerHTML = blocVide("🕳️", "Trajet introuvable", e.message, `<a href="#/trajets" class="btn">Retour</a>`); return; }

    const moi = Session.etudiant;
    const estMien = moi && moi.id === t.conducteurId;
    let maDemande = null;
    if (moi && !estMien) {
        try { maDemande = (await API.mesDemandes()).find(d => d.trajetId === t.id) || null; } catch (e) { }
    }
    const co2 = t.distanceKm ? (t.distanceKm * 0.12).toFixed(1) : null;

    racine.innerHTML = `<div class="page">
      <a href="#/trajets" class="btn btn-petit" style="margin-bottom:1.2rem">← Tous les trajets</a>
      <div class="deux-colonnes">
        <div class="pile">
          <div class="carte detail-entete apparait">
            <div class="ligne espace"><span class="puce lime">${esc(dateLongue(t.dateDepart))} · ${esc(t.heureDepart)}</span>${puceStatut(t.statut)}</div>
            <div style="margin-top:1.4rem">${itineraire(t)}</div>
            <div class="infos">
              <div class="info"><div class="valeur">${prixTexte(t.prix)}</div><div class="libelle">par place</div></div>
              <div class="info"><div class="valeur">${t.placesDisponibles}/${t.placesTotal}</div><div class="libelle">places libres</div></div>
              <div class="info"><div class="valeur">${t.prixConseille != null ? prixTexte(t.prixConseille) : "—"}</div><div class="libelle">prix conseillé (SOAP)</div></div>
            </div>
          </div>
          ${t.description ? `<div class="carte apparait" style="animation-delay:.1s"><h3>📝 Le mot du conducteur</h3><p style="margin-top:.5rem">${esc(t.description)}</p></div>` : ""}
          <div class="carte apparait" style="animation-delay:.15s">
            <h3 style="margin-bottom:1rem">🧑‍✈️ Conducteur</h3>
            <div class="conducteur">${avatar(t.conducteurNom, t.conducteurId)}
              <div><div class="nom">${esc(t.conducteurNom)}</div>
              <div class="verifie">✔ Étudiant(e) ${esc(t.conducteurEtablissement)} vérifié(e)</div>
              ${t.conducteurVoiture ? `<div class="discret">🚘 ${esc(t.conducteurVoiture)}</div>` : ""}</div></div>
            ${t.entreEtudiantes ? `<p style="margin-top:1rem"><span class="puce rose">💜 Trajet réservé aux étudiantes</span></p>` : ""}
          </div>
          ${co2 ? `<div class="co2 apparait" style="animation-delay:.2s"><span class="feuille">🌱</span>
            <div><b>${co2} kg de CO₂ économisés</b> par passager sur ce trajet, comparé à une voiture de plus sur la route.</div></div>` : ""}
        </div>
        <div class="carte apparait" style="animation-delay:.1s;position:sticky;top:90px" id="zone-resa"></div>
      </div></div>`;

    const zone = $("#zone-resa");
    if (!moi) {
        zone.innerHTML = `<h3>Envie de monter ? 🙌</h3><p class="sous-titre" style="margin:.6rem 0 1.2rem">Connecte-toi pour réserver une place.</p>
            <a class="btn btn-lime btn-plein" href="#/connexion">Se connecter</a>`;
    } else if (estMien) {
        zone.innerHTML = `<h3>C'est ton trajet 😎</h3><p class="sous-titre" style="margin:.6rem 0 1.2rem">
            ${t.demandesEnAttente} demande(s) en attente.</p>
            <a class="btn btn-lime btn-plein" href="#/mes-trajets">Gérer mes trajets</a>`;
    } else if (maDemande && ["EN_ATTENTE", "ACCEPTEE"].includes(maDemande.statut)) {
        zone.innerHTML = `<h3>Ta demande</h3><div style="margin:.8rem 0">${puceStatut(maDemande.statut)}</div>
            <p class="sous-titre">${maDemande.nbPlaces} place(s) demandée(s).</p>
            <div class="pile" style="margin-top:1.2rem">
              ${maDemande.statut === "ACCEPTEE" ? `<a class="btn btn-violet btn-plein" href="#/messages/${maDemande.id}">💬 Discuter avec le conducteur</a>` : ""}
              <button class="btn btn-plein" id="annuler">Annuler ma demande</button></div>`;
        $("#annuler").addEventListener("click", async () => {
            if (!await confirmer("Annuler ta demande ?", "Le conducteur sera prévenu.", "Oui, annuler")) return;
            try { const r = await API.annulerDemande(maDemande.id); toast("succes", "C'est fait", r.message); App.recharger(); }
            catch (e) { toastErreur(e); }
        });
    } else if (t.statut !== "ACTIF" || t.placesDisponibles === 0) {
        zone.innerHTML = `<h3>Trajet indisponible</h3><p class="sous-titre" style="margin-top:.6rem">
            ${t.placesDisponibles === 0 ? "Il n'y a plus de place 😢" : "Ce trajet n'est plus actif."}</p>`;
    } else if (t.entreEtudiantes && moi.genre !== "F") {
        zone.innerHTML = `<h3>💜 Entre étudiantes</h3><p class="sous-titre" style="margin-top:.6rem">La conductrice a réservé ce trajet aux passagères.</p>`;
    } else {
        let nb = 1;
        zone.innerHTML = `<h3>Réserver 🎟️</h3>
          ${maDemande && maDemande.statut === "REFUSEE" ? `<p class="erreur-form visible" style="margin-top:.8rem">Ta précédente demande a été refusée.</p>` : ""}
          <div class="pile" style="margin-top:1rem">
            <div class="champ"><label>Nombre de places</label>
              <div class="compteur-places"><button type="button" data-d="-1">−</button><span id="nb">1</span><button type="button" data-d="1">+</button></div></div>
            <div class="champ"><label>Message au conducteur (facultatif)</label>
              <textarea class="input" id="msg" maxlength="300" placeholder="Salut ! Je peux monter à…"></textarea></div>
            <div class="ligne espace"><span class="discret">Total</span><b id="total" style="font-size:1.3rem;font-family:var(--font-title)">${prixTexte(t.prix)}</b></div>
            <button class="btn btn-lime btn-grand btn-plein" id="demander">Demander une place</button>
          </div>`;
        zone.querySelector(".compteur-places").addEventListener("click", e => {
            const d = +e.target.dataset.d || 0;
            nb = Math.min(t.placesDisponibles, Math.max(1, nb + d));
            $("#nb").textContent = nb;
            $("#total").textContent = t.prix == null ? "Libre" : prixTexte(t.prix * nb);
        });
        $("#demander").addEventListener("click", async (e) => {
            try {
                await avecChargement(e.currentTarget, () => API.demander(t.id, { nbPlaces: nb, message: $("#msg").value }));
                toast("succes", "Demande envoyée 🚀", "Le conducteur a reçu une notification.");
                App.recharger();
            } catch (err) { toastErreur(err); }
        });
    }
}

/* =============================== PUBLIER / MODIFIER =============================== */
async function pagePublier(racine, params) {
    const moi = Session.etudiant;
    const edition = params[0] ? +params[0] : null;
    if (!moi.estConducteur) {
        racine.innerHTML = `<div class="page">${blocVide("🚘", "Active le mode conducteur",
            "Ajoute ta voiture dans ton profil pour pouvoir publier des trajets.", `<a href="#/profil" class="btn btn-lime">Aller au profil</a>`)}</div>`;
        return;
    }
    let t = { villeDepart: "Sfax", destination: "", pointRdv: "", dateDepart: "", heureDepart: "08:00", placesTotal: 3,
              prix: null, description: "", entreEtudiantes: false };
    if (edition) {
        try { t = await API.trajet(edition); } catch (e) { toastErreur(e); location.hash = "#/mes-trajets"; return; }
    }
    const liste = await villes();

    racine.innerHTML = `<div class="page">
      <div class="page-titre"><div><h1>${edition ? "Modifier mon trajet ✏️" : "Publier un <span class='surligne'>trajet</span> 🚀"}</h1>
        <p class="sous-titre">Remplis le formulaire, l'aperçu se met à jour en direct.</p></div></div>
      <div class="deux-colonnes">
        <form class="carte pile" id="form-trajet" novalidate>
          <div class="erreur-form" id="err"></div>
          <div class="form-grille">
            <div class="champ"><label>Départ</label><select class="input" name="villeDepart">${optionsVilles(liste, t.villeDepart)}</select></div>
            <div class="champ"><label>Destination</label><select class="input" name="destination">${optionsVilles(liste, t.destination)}</select></div>
            <div class="champ large"><label>Point de rendez-vous</label><select class="input" name="pointRdvChoix"></select>
              <input class="input" name="pointRdvLibre" placeholder="Précise le lieu" style="display:none;margin-top:.5rem" maxlength="120"></div>
            <div class="champ"><label>Date</label><input class="input" type="date" name="dateDepart" min="${aujourdhui()}" value="${esc(t.dateDepart)}"></div>
            <div class="champ"><label>Heure</label><input class="input" type="time" name="heureDepart" value="${esc(t.heureDepart)}"></div>
            <div class="champ"><label>Places proposées</label>
              <div class="compteur-places"><button type="button" data-d="-1">−</button><span id="places">${t.placesTotal}</span><button type="button" data-d="1">+</button></div></div>
            <div class="champ"><label>Prix par place (DT)</label><input class="input" type="number" name="prix" min="0" max="200" step="0.5" placeholder="Vide = libre" value="${t.prix ?? ""}"></div>
            <div class="large"><button type="button" class="btn btn-petit" id="btn-prix">💡 Calculer le prix conseillé</button>
              <p class="discret" id="explication-prix" style="margin-top:.5rem"></p></div>
            <div class="champ large"><label>Description</label><textarea class="input" name="description" maxlength="500" placeholder="Ambiance, bagages, arrêts possibles…">${esc(t.description || "")}</textarea></div>
          </div>
          ${moi.genre === "F" ? `<label class="interrupteur"><input type="checkbox" name="entreEtudiantes" ${t.entreEtudiantes ? "checked" : ""}><span class="piste"></span>
            <span><b>💜 Entre étudiantes</b> — seules les passagères pourront réserver</span></label>` : ""}
          <button class="btn btn-lime btn-grand btn-plein" type="submit">${edition ? "Enregistrer les modifications" : "Publier mon trajet"}</button>
        </form>
        <div style="position:sticky;top:90px"><p class="discret" style="margin-bottom:.6rem">👀 Aperçu</p><div id="apercu"></div></div>
      </div></div>`;

    const form = $("#form-trajet");
    let places = t.placesTotal;

    function majPointsRdv() {
        const v = liste.find(x => x.nom === form.villeDepart.value);
        const pts = v ? v.pointsRdv : [];
        const autre = t.pointRdv && !pts.includes(t.pointRdv);
        form.pointRdvChoix.innerHTML = `<option value="">— Aucun —</option>` +
            pts.map(p => `<option ${p === t.pointRdv ? "selected" : ""}>${esc(p)}</option>`).join("") +
            `<option value="__autre" ${autre ? "selected" : ""}>Autre lieu…</option>`;
        form.pointRdvLibre.value = autre ? t.pointRdv : "";
        form.pointRdvLibre.style.display = autre ? "block" : "none";
    }
    function lire() {
        const choix = form.pointRdvChoix.value;
        return {
            villeDepart: form.villeDepart.value, destination: form.destination.value,
            pointRdv: choix === "__autre" ? form.pointRdvLibre.value.trim() : choix,
            dateDepart: form.dateDepart.value, heureDepart: form.heureDepart.value, placesTotal: places,
            prix: form.prix.value === "" ? null : +form.prix.value, description: form.description.value,
            entreEtudiantes: form.entreEtudiantes ? form.entreEtudiantes.checked : false
        };
    }
    function majApercu() {
        const d = lire();
        $("#apercu").innerHTML = carteTrajet({ ...t, ...d, id: 0, villeDepart: d.villeDepart || "Départ", destination: d.destination || "Destination",
            dateDepart: d.dateDepart || aujourdhui(), placesDisponibles: places - (t.placesTotal - (t.placesDisponibles ?? t.placesTotal)),
            conducteurNom: moi.prenom + " " + moi.nom, conducteurId: moi.id, conducteurEtablissement: moi.etablissementCode });
    }

    majPointsRdv(); majApercu();
    form.villeDepart.addEventListener("change", () => { t.pointRdv = ""; majPointsRdv(); });
    form.pointRdvChoix.addEventListener("change", () => {
        form.pointRdvLibre.style.display = form.pointRdvChoix.value === "__autre" ? "block" : "none";
    });
    form.addEventListener("input", majApercu);
    form.addEventListener("change", majApercu);
    form.querySelector(".compteur-places").addEventListener("click", e => {
        places = Math.min(8, Math.max(1, places + (+e.target.dataset.d || 0)));
        $("#places").textContent = places; majApercu();
    });
    $("#btn-prix").addEventListener("click", async (e) => {
        const d = lire();
        if (!d.villeDepart || !d.destination) { toast("info", "Choisis d'abord le départ et la destination"); return; }
        try {
            const p = await avecChargement(e.currentTarget, () => API.prix(d.villeDepart, d.destination, places));
            form.prix.value = p.prixParPlace; majApercu();
            $("#explication-prix").innerHTML = `📏 ${p.distanceKm} km (${p.methode === "DIRECTE" ? "distance connue" : "estimation GPS"}) ·
                ⛽ ${p.coutCarburantTotal.toFixed(2)} DT de carburant partagés entre toi et ${places} passager(s)
                → <b>${prixTexte(p.prixParPlace)} / place</b>. 🌱 ${p.co2EconomiseKgParPassager} kg CO₂ évités par passager.`;
        } catch (err) { toastErreur(err); }
    });
    form.addEventListener("submit", async e => {
        e.preventDefault();
        $("#err").classList.remove("visible");
        try {
            const d = lire();
            await avecChargement(form.querySelector("button[type=submit]"),
                () => edition ? API.modifierTrajet(edition, d) : API.publier(d));
            if (!edition) confettis(40);
            toast("succes", edition ? "Trajet modifié" : "Trajet publié 🎉", edition ? "Les passagers acceptés ont été prévenus." : "Les étudiants peuvent maintenant réserver.");
            location.hash = "#/mes-trajets";
        } catch (err) {
            const box = $("#err"); box.textContent = err.message; void box.offsetWidth; box.classList.add("visible");
            box.scrollIntoView({ behavior: "smooth", block: "center" });
        }
    });
}

/* =============================== MES TRAJETS (conducteur) =============================== */
async function pageMesTrajets(racine) {
    let onglet = "avenir";
    racine.innerHTML = `<div class="page">
      <div class="page-titre"><div><h1>Mes trajets 🚘</h1><p class="sous-titre">Gère tes annonces et réponds aux demandes.</p></div>
        <a href="#/publier" class="btn btn-lime">➕ Nouveau trajet</a></div>
      <div class="onglets"><button class="onglet actif" data-o="avenir">À venir</button><button class="onglet" data-o="historique">Historique</button></div>
      <div id="liste">${squelettes(2)}</div></div>`;

    let trajets = [];
    async function charger() {
        try { trajets = await API.mesTrajets(); afficher(); }
        catch (e) { $("#liste").innerHTML = blocVide("😵", "Impossible de charger", e.message); }
    }
    function afficher() {
        const l = trajets.filter(t => onglet === "avenir" ? t.statut === "ACTIF" : t.statut !== "ACTIF");
        if (!l.length) {
            $("#liste").innerHTML = onglet === "avenir"
                ? blocVide("🛣️", "Aucun trajet à venir", "Publie ton prochain trajet en 30 secondes.", `<a href="#/publier" class="btn btn-lime">Publier</a>`)
                : blocVide("📜", "Pas encore d'historique", "Tes trajets terminés ou annulés apparaîtront ici.");
            return;
        }
        $("#liste").innerHTML = `<div class="pile">${l.map((t, i) => `
          <div class="carte apparait" style="animation-delay:${i * 60}ms" data-trajet="${t.id}">
            <div class="ligne espace" style="align-items:flex-start">
              <div class="ligne" style="gap:1.2rem;align-items:flex-start">
                <div class="date-bloc"><span class="jour">${esc(dateCourte(t.dateDepart))}</span><span class="heure">${esc(t.heureDepart)}</span></div>
                ${itineraire(t)}
              </div>
              <div class="pile" style="align-items:flex-end;gap:.5rem">
                ${puceStatut(t.statut)} ${sieges(t.placesTotal, t.placesDisponibles)}
                <span class="prix-bulle" style="font-size:1rem">${prixTexte(t.prix)}</span>
              </div>
            </div>
            <div class="ligne" style="margin-top:1.2rem">
              <button class="btn btn-petit btn-violet" data-action="demandes">📥 Demandes ${t.demandesEnAttente ? `<span class="puce lime" style="padding:0 .5rem">${t.demandesEnAttente} nouvelle(s)</span>` : ""}</button>
              ${t.statut === "ACTIF" ? `<a class="btn btn-petit" href="#/publier/${t.id}">✏️ Modifier</a>
              <button class="btn btn-petit btn-coral" data-action="supprimer">🗑️ Annuler / supprimer</button>` : ""}
              <a class="btn btn-petit" href="#/trajet/${t.id}">👁️ Voir</a>
            </div>
            <div class="pile zone-demandes" style="margin-top:1rem;display:none"></div>
          </div>`).join("")}</div>`;
    }

    async function afficherDemandes(carte, id) {
        const zone = carte.querySelector(".zone-demandes");
        zone.style.display = "flex";
        zone.innerHTML = `<p class="discret">Chargement…</p>`;
        try {
            const ds = await API.demandesDuTrajet(id);
            zone.innerHTML = ds.length ? ds.map(d => `
              <div class="demande-ligne">
                ${avatar(d.passagerNom, d.passagerId)}
                <div class="infos-p"><b>${esc(d.passagerNom)}</b> <span class="verifie">✔ ${esc(d.passagerEtablissement)}</span>
                  <div class="discret">${d.nbPlaces} place(s) · ${ilYa(d.dateDemande)} ${d.passagerTelephone ? `· 📞 ${esc(d.passagerTelephone)}` : ""}</div>
                  ${d.message ? `<div class="msg">« ${esc(d.message)} »</div>` : ""}</div>
                ${puceStatut(d.statut)}
                ${d.statut === "EN_ATTENTE" ? `<button class="btn btn-petit btn-vert" data-rep="ACCEPTEE" data-d="${d.id}">✓ Accepter</button>
                  <button class="btn btn-petit" data-rep="REFUSEE" data-d="${d.id}">✕ Refuser</button>` : ""}
                ${d.statut === "ACCEPTEE" ? `<a class="btn btn-petit btn-violet" href="#/messages/${d.id}">💬 Discuter</a>` : ""}
              </div>`).join("") : `<p class="discret">Aucune demande pour l'instant. Patience ⏳</p>`;
        } catch (e) { zone.innerHTML = `<p class="erreur-form visible">${esc(e.message)}</p>`; }
    }

    racine.addEventListener("click", async e => {
        const ong = e.target.closest(".onglet");
        if (ong) {
            onglet = ong.dataset.o;
            $$(".onglet", racine).forEach(o => o.classList.toggle("actif", o === ong));
            afficher(); return;
        }
        const carte = e.target.closest("[data-trajet]"); if (!carte) return;
        const id = +carte.dataset.trajet;
        const action = e.target.closest("[data-action]")?.dataset.action;
        const rep = e.target.closest("[data-rep]");
        if (action === "demandes") {
            const zone = carte.querySelector(".zone-demandes");
            if (zone.style.display === "flex") zone.style.display = "none"; else afficherDemandes(carte, id);
        } else if (action === "supprimer") {
            if (!await confirmer("Annuler ce trajet ?", "S'il a déjà reçu des demandes, il sera annulé et les passagers prévenus. Sinon il sera supprimé.", "Oui, annuler")) return;
            try { const r = await API.supprimerTrajet(id); toast("succes", r.action === "SUPPRIME" ? "Trajet supprimé" : "Trajet annulé", r.message); charger(); }
            catch (err) { toastErreur(err); }
        } else if (rep) {
            try {
                await avecChargement(rep, () => API.repondre(+rep.dataset.d, rep.dataset.rep));
                if (rep.dataset.rep === "ACCEPTEE") { confettis(50); toast("succes", "Passager accepté 🎉", "La messagerie est ouverte avec lui/elle."); }
                else toast("info", "Demande refusée");
                await charger();
                const nouvelleCarte = $(`[data-trajet="${id}"]`, racine);
                if (nouvelleCarte) afficherDemandes(nouvelleCarte, id);
            } catch (err) { toastErreur(err); }
        }
    });
    charger();
}

/* =============================== MES DEMANDES (passager) =============================== */
async function pageMesDemandes(racine) {
    let onglet = "encours";
    racine.innerHTML = `<div class="page">
      <div class="page-titre"><div><h1>Mes réservations 🎟️</h1><p class="sous-titre">Suis l'état de tes demandes de place.</p></div>
        <a href="#/trajets" class="btn btn-lime">🔎 Trouver un trajet</a></div>
      <div class="onglets"><button class="onglet actif" data-o="encours">En cours</button><button class="onglet" data-o="historique">Historique</button></div>
      <div id="liste">${squelettes(2)}</div></div>`;
    let demandes = [];
    const enCours = d => ["EN_ATTENTE", "ACCEPTEE"].includes(d.statut) && d.trajetStatut === "ACTIF";

    async function charger() {
        try { demandes = await API.mesDemandes(); afficher(); }
        catch (e) { $("#liste").innerHTML = blocVide("😵", "Impossible de charger", e.message); }
    }
    function afficher() {
        const l = demandes.filter(d => onglet === "encours" ? enCours(d) : !enCours(d));
        if (!l.length) {
            $("#liste").innerHTML = blocVide(onglet === "encours" ? "🧳" : "📜", onglet === "encours" ? "Aucune réservation en cours" : "Historique vide",
                "Trouve un trajet et demande une place en un clic.", `<a href="#/trajets" class="btn btn-lime">Rechercher</a>`);
            return;
        }
        $("#liste").innerHTML = `<div class="grille">${l.map((d, i) => `
          <div class="carte trajet-carte apparait" style="animation-delay:${i * 60}ms" data-demande="${d.id}">
            <div class="trajet-haut"><div class="date-bloc"><span class="jour">${esc(dateCourte(d.dateDepart))}</span><span class="heure">${esc(d.heureDepart)}</span></div>
              ${puceStatut(d.statut)}</div>
            ${itineraire(d)}
            <div class="trajet-bas">
              <div class="conducteur">${avatar(d.conducteurNom, d.conducteurId)}<div><div class="nom">${esc(d.conducteurNom)}</div>
                <div class="discret">${d.conducteurVoiture ? "🚘 " + esc(d.conducteurVoiture) : ""} ${d.conducteurTelephone ? "· 📞 " + esc(d.conducteurTelephone) : ""}</div></div></div>
              <b>${d.nbPlaces} pl. · ${d.prix == null ? "Libre" : prixTexte(d.prix * d.nbPlaces)}</b>
            </div>
            ${d.trajetStatut !== "ACTIF" && d.statut !== "REFUSEE" ? `<span class="discret">Trajet ${esc(LIBELLES[d.trajetStatut] || d.trajetStatut)}</span>` : ""}
            <div class="ligne">
              ${d.statut === "ACCEPTEE" ? `<a class="btn btn-petit btn-violet" href="#/messages/${d.id}">💬 Discuter</a>` : ""}
              ${enCours(d) ? `<button class="btn btn-petit" data-annuler="${d.id}">Annuler</button>` : ""}
              <a class="btn btn-petit" href="#/trajet/${d.trajetId}">Voir le trajet</a>
            </div>
          </div>`).join("")}</div>`;
    }
    racine.addEventListener("click", async e => {
        const ong = e.target.closest(".onglet");
        if (ong) { onglet = ong.dataset.o; $$(".onglet", racine).forEach(o => o.classList.toggle("actif", o === ong)); afficher(); return; }
        const b = e.target.closest("[data-annuler]");
        if (b) {
            if (!await confirmer("Annuler cette réservation ?", "Le conducteur sera prévenu et la place libérée.", "Oui, annuler")) return;
            try { const r = await API.annulerDemande(+b.dataset.annuler); toast("succes", "Annulée", r.message); charger(); }
            catch (err) { toastErreur(err); }
        }
    });
    charger();
}

/* =============================== MESSAGERIE =============================== */
async function pageMessages(racine, params) {
    const actif = params[0] ? +params[0] : null;
    const moi = Session.etudiant;
    racine.innerHTML = `<div class="page">
      <div class="page-titre"><div><h1>Messages 💬</h1><p class="sous-titre">Cale le lieu et l'heure du rendez-vous avec ton conducteur ou tes passagers.</p></div></div>
      <div class="messagerie ${actif ? "conv-ouverte" : ""}">
        <div class="carte convs convs-carte" id="convs"><p class="discret" style="padding:1rem">Chargement…</p></div>
        <div class="carte chat" id="chat">${actif ? "" : `<div class="chat-vide"><div><span style="font-size:3.5rem">💬</span><h3>Choisis une conversation</h3>
          <p class="sous-titre">Les conversations s'ouvrent quand une demande est acceptée.</p></div></div>`}</div>
      </div></div>`;

    let conversations = [];
    async function chargerConvs() {
        try {
            conversations = await API.conversations();
            $("#convs").innerHTML = conversations.length ? conversations.map(c => `
              <a class="conv ${c.demandeId === actif ? "actif" : ""}" href="#/messages/${c.demandeId}">
                ${avatar(c.autreNom, c.autreId)}
                <div class="texte"><div class="ligne espace"><b>${esc(c.autreNom)}</b><span class="discret" style="font-size:.72rem">${ilYa(c.dateDernierMessage)}</span></div>
                  <div class="discret" style="font-size:.78rem">${esc(c.villeDepart)} → ${esc(c.destination)} · ${c.monRole === "CONDUCTEUR" ? "passager" : "conducteur"}</div>
                  <div class="apercu">${esc(c.dernierMessage || "Dites bonjour 👋")}</div></div>
                ${c.nonLus ? `<span class="nb">${c.nonLus}</span>` : ""}
              </a>`).join("")
                : `<div class="vide"><span class="emoji">🫥</span><p class="sous-titre">Aucune conversation pour l'instant.</p></div>`;
        } catch (e) { $("#convs").innerHTML = `<p class="erreur-form visible">${esc(e.message)}</p>`; }
    }
    await chargerConvs();
    const timerConvs = setInterval(chargerConvs, 8000);
    if (!actif) return () => clearInterval(timerConvs);

    // ----- conversation ouverte -----
    let demande;
    try { demande = await API.demande(actif); }
    catch (e) { $("#chat").innerHTML = `<div class="chat-vide"><div><h3>Conversation indisponible</h3><p class="sous-titre">${esc(e.message)}</p></div></div>`; return () => clearInterval(timerConvs); }
    const jeSuisConducteur = demande.conducteurId === moi.id;
    const autreNom = jeSuisConducteur ? demande.passagerNom : demande.conducteurNom;
    const autreId = jeSuisConducteur ? demande.passagerId : demande.conducteurId;
    const ouverte = demande.statut === "ACCEPTEE";

    $("#chat").innerHTML = `
      <div class="chat-entete">
        <a href="#/messages" class="btn btn-icone btn-petit" title="Retour">←</a>
        ${avatar(autreNom, autreId)}
        <div style="flex:1;min-width:0"><b>${esc(autreNom)}</b>
          <div class="discret">${esc(demande.villeDepart)} → ${esc(demande.destination)} · ${esc(dateCourte(demande.dateDepart))} ${esc(demande.heureDepart)}
          ${demande.pointRdv ? " · 📍 " + esc(demande.pointRdv) : ""}</div></div>
        ${puceStatut(demande.statut)}
      </div>
      <div class="chat-fil" id="fil"></div>
      ${ouverte ? `<form class="chat-saisie" id="saisie"><input class="input" name="contenu" placeholder="Écris un message…" maxlength="1000" autocomplete="off">
          <button class="btn btn-lime" type="submit">Envoyer ➤</button></form>`
        : `<div class="chat-ferme">🔒 Conversation fermée : la demande est ${esc((LIBELLES[demande.statut] || demande.statut).toLowerCase())}.</div>`}`;

    const fil = $("#fil");
    let dernierId = 0, derniereDate = "";
    function ajouter(messages) {
        const enBas = fil.scrollHeight - fil.scrollTop - fil.clientHeight < 80;
        if (messages.length) $("#vide")?.remove();
        messages.forEach(m => {
            if (m.id <= dernierId) return;
            const jour = m.dateEnvoi.slice(0, 10);
            if (jour !== derniereDate) {
                fil.insertAdjacentHTML("beforeend", `<span class="separateur-date">${esc(dateCourte(jour))}</span>`);
                derniereDate = jour;
            }
            fil.insertAdjacentHTML("beforeend", `<div class="bulle ${m.expediteurId === moi.id ? "moi" : ""}">${esc(m.contenu)}<span class="heure">${heureDe(m.dateEnvoi)}</span></div>`);
            dernierId = m.id;
        });
        if (enBas || messages.some(m => m.expediteurId === moi.id)) fil.scrollTop = fil.scrollHeight;
    }
    async function actualiser() {
        try { ajouter(await API.messages(actif, dernierId)); } catch (e) { /* on réessaie au prochain tour */ }
    }
    await actualiser();
    if (!dernierId) fil.innerHTML = `<div class="chat-vide" id="vide"><div><span style="font-size:3rem">👋</span><p class="sous-titre">Envoie le premier message !</p></div></div>`;
    fil.scrollTop = fil.scrollHeight;
    App.majCompteurs();
    const timerMsg = setInterval(actualiser, 3000);           // actualisation périodique (polling)

    if (ouverte) {
        const form = $("#saisie");
        form.contenu.focus();
        form.addEventListener("submit", async e => {
            e.preventDefault();
            const contenu = form.contenu.value.trim(); if (!contenu) return;
            form.contenu.value = "";
            try { const m = await API.envoyer(actif, contenu); ajouter([m]); chargerConvs(); }
            catch (err) { toastErreur(err); form.contenu.value = contenu; }
        });
    }
    return () => { clearInterval(timerMsg); clearInterval(timerConvs); };
}

/* =============================== NOTIFICATIONS =============================== */
const ICONES_NOTIF = {
    NOUVELLE_DEMANDE: ["🙋", "var(--amber-soft)"], DEMANDE_ACCEPTEE: ["🎉", "var(--green-soft)"],
    DEMANDE_REFUSEE: ["😕", "var(--coral-soft)"], DEMANDE_ANNULEE: ["🚫", "var(--coral-soft)"],
    NOUVEAU_MESSAGE: ["💬", "var(--violet-soft)"], TRAJET_MODIFIE: ["✏️", "var(--sky-soft)"],
    TRAJET_ANNULE: ["🛑", "var(--coral-soft)"], BIENVENUE: ["🚗", "var(--lime)"]
};
function lienNotif(n) {
    switch (n.type) {
        case "NOUVELLE_DEMANDE": case "DEMANDE_ANNULEE": return "#/mes-trajets";
        case "NOUVEAU_MESSAGE": return "#/messages/" + n.referenceId;
        case "DEMANDE_ACCEPTEE": return "#/messages/" + n.referenceId;
        case "BIENVENUE": return "#/trajets";
        default: return "#/mes-demandes";
    }
}
async function pageNotifications(racine) {
    let filtre = false;
    racine.innerHTML = `<div class="page">
      <div class="page-titre"><div><h1>Notifications 🔔</h1><p class="sous-titre">Demandes, réponses, messages : tout ce qui bouge.</p></div>
        <button class="btn" id="tout-lire">✓ Tout marquer comme lu</button></div>
      <div class="onglets"><button class="onglet actif" data-f="0">Toutes</button><button class="onglet" data-f="1">Non lues</button></div>
      <div class="carte" style="padding:0;overflow:hidden" id="liste"><div style="padding:1.4rem">${squelettes(1)}</div></div></div>`;

    async function charger() {
        try {
            const ns = await API.notifications(filtre);
            $("#liste").innerHTML = ns.length ? ns.map((n, i) => {
                const [ic, bg] = ICONES_NOTIF[n.type] || ["🔔", "var(--paper)"];
                return `<div class="notif ${n.lue ? "" : "non-lue"}" style="animation-delay:${Math.min(i, 10) * 40}ms" data-n="${n.id}" data-lien="${lienNotif(n)}">
                  <span class="icone-notif" style="background:${bg}">${ic}</span>
                  <div class="corps"><b>${esc(n.titre)}</b>${n.lue ? "" : `<span class="point-nl"></span>`}<div>${esc(n.contenu)}</div>
                    <span class="discret">${ilYa(n.dateCreation)}</span></div>
                  <button class="btn btn-icone btn-petit" data-suppr="${n.id}" title="Supprimer">✕</button></div>`;
            }).join("") : blocVide("🌤️", filtre ? "Tout est lu !" : "Aucune notification", "Tu es à jour.");
        } catch (e) { $("#liste").innerHTML = blocVide("😵", "Erreur", e.message); }
    }
    racine.addEventListener("click", async e => {
        const ong = e.target.closest(".onglet");
        if (ong) { filtre = ong.dataset.f === "1"; $$(".onglet", racine).forEach(o => o.classList.toggle("actif", o === ong)); charger(); return; }
        const suppr = e.target.closest("[data-suppr]");
        if (suppr) {
            try { await API.supprimerNotif(+suppr.dataset.suppr); suppr.closest(".notif").remove(); App.majCompteurs(); }
            catch (err) { toastErreur(err); }
            return;
        }
        if (e.target.closest("#tout-lire")) {
            try { const r = await API.toutLire(); toast("succes", "C'est lu ✓", r.message); charger(); App.majCompteurs(); } catch (err) { toastErreur(err); }
            return;
        }
        const n = e.target.closest(".notif");
        if (n) {
            try { await API.lireNotif(+n.dataset.n); } catch (err) { }
            App.majCompteurs();
            location.hash = n.dataset.lien;
        }
    });
    charger();
}

/* =============================== PROFIL =============================== */
async function pageProfil(racine) {
    let moi;
    try { moi = await API.moi(); Session.ecrire("etudiant", moi); } catch (e) { toastErreur(e); return; }
    racine.innerHTML = `<div class="page pile" style="gap:1.6rem">
      <div class="carte profil-entete apparait">
        ${avatar(moi.prenom + " " + moi.nom, moi.id)}
        <div style="flex:1"><h1>${esc(moi.prenom)} ${esc(moi.nom)}</h1>
          <p style="font-weight:500">${esc(moi.etablissementNom)}</p>
          <div class="ligne" style="margin-top:.6rem">
            <span class="puce">🛡️ Vérifié par l'université</span><span class="puce">🎓 ${esc(moi.niveau)} · ${esc(moi.filiere)}</span>
            ${moi.estConducteur ? `<span class="puce violet">🚘 Conducteur·rice</span>` : `<span class="puce">🧳 Passager·ère</span>`}
          </div></div>
      </div>
      <div class="stats-profil" id="stats">${squelettes(1)}</div>
      <div class="deux-colonnes">
        <form class="carte pile apparait" id="form-profil">
          <h2>Mon profil</h2>
          <div class="erreur-form" id="err"></div>
          <div class="form-grille">
            <div class="champ"><label>Email</label><input class="input" value="${esc(moi.email)}" disabled></div>
            <div class="champ"><label>N° d'inscription</label><input class="input" value="${esc(moi.numInscription)}" disabled></div>
            <div class="champ large"><label>Téléphone</label><input class="input" name="telephone" value="${esc(moi.telephone || "")}" placeholder="22 123 456">
              <span class="aide">Partagé uniquement avec les personnes dont la demande est acceptée.</span></div>
            <div class="champ large"><label>Bio</label><textarea class="input" name="bio" maxlength="255" placeholder="Ta playlist, tes horaires…">${esc(moi.bio || "")}</textarea></div>
          </div>
          <label class="interrupteur"><input type="checkbox" name="estConducteur" ${moi.estConducteur ? "checked" : ""}><span class="piste"></span><span><b>Mode conducteur</b> — je propose des trajets</span></label>
          <div class="champ" id="champ-voiture" style="display:${moi.estConducteur ? "flex" : "none"}"><label>Ma voiture</label><input class="input" name="voiture" value="${esc(moi.voiture || "")}" placeholder="ex. Kia Picanto grise"></div>
          <button class="btn btn-lime btn-plein" type="submit">Enregistrer</button>
        </form>
        <div class="pile">
          <div class="carte apparait" style="animation-delay:.1s"><h3>Session</h3><p class="sous-titre" style="margin:.5rem 0 1rem">Membre depuis le ${new Date(moi.dateInscription).toLocaleDateString("fr-FR")}.</p>
            <button class="btn btn-plein" id="deconnexion">👋 Se déconnecter</button></div>
          <div class="carte zone-danger apparait" style="animation-delay:.2s"><h3>Zone sensible</h3>
            <p class="sous-titre" style="margin:.5rem 0 1rem">Supprime ton compte, tes trajets, tes demandes et tes messages. Irréversible.</p>
            <button class="btn btn-coral btn-plein" id="supprimer">🗑️ Supprimer mon compte</button></div>
        </div>
      </div></div>`;

    API.stats().then(s => {
        const items = [["🚘", s.trajetsPublies, "trajets publiés"], ["🧳", s.trajetsPassager, "trajets en passager"],
                       ["🙌", s.passagersTransportes, "passagers transportés"], ["📏", s.kmPartages, "km partagés"],
                       ["🌱", s.co2EconomiseKg, "kg de CO₂ économisés"]];
        $("#stats").innerHTML = items.map(([e, n, l], i) => `<div class="carte stat-p apparait" style="animation-delay:${i * 70}ms;background:${["var(--violet-soft)", "var(--sky-soft)", "var(--amber-soft)", "#ffe1f3", "var(--green-soft)"][i]}">
            <div class="emoji">${e}</div><div class="nombre" data-n="${n}">0</div><div class="discret">${l}</div></div>`).join("");
        $$("#stats [data-n]").forEach(el => {
            const cible = +el.dataset.n;
            if (Number.isInteger(cible)) compterJusqua(el, cible); else el.textContent = cible;
        });
        if (s.demandesEnAttente) toast("info", `${s.demandesEnAttente} demande(s) en attente`, "Clique pour y répondre.", () => location.hash = "#/mes-trajets");
    }).catch(() => { $("#stats").innerHTML = ""; });

    const form = $("#form-profil");
    form.estConducteur.addEventListener("change", () => { $("#champ-voiture").style.display = form.estConducteur.checked ? "flex" : "none"; });
    form.addEventListener("submit", async e => {
        e.preventDefault();
        try {
            const maj = await avecChargement(form.querySelector("button[type=submit]"), () => API.modifierProfil({
                telephone: form.telephone.value, bio: form.bio.value, estConducteur: form.estConducteur.checked, voiture: form.voiture.value }));
            Session.ecrire("etudiant", maj); App.majNav();
            toast("succes", "Profil enregistré ✓");
        } catch (err) { const b = $("#err"); b.textContent = err.message; void b.offsetWidth; b.classList.add("visible"); }
    });
    $("#deconnexion").addEventListener("click", () => App.deconnecter());
    $("#supprimer").addEventListener("click", async () => {
        if (!await confirmer("Supprimer ton compte ?", "Toutes tes données seront effacées. Les passagers de tes trajets seront prévenus.", "Supprimer définitivement")) return;
        try { await API.supprimerCompte(); Session.effacer(); App.majNav(); toast("info", "Compte supprimé", "À bientôt peut-être 👋"); location.hash = "#/"; }
        catch (err) { toastErreur(err); }
    });
}
