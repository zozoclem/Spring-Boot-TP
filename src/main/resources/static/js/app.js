// ===========================================================
//  UTILITAIRE : fetch API qui ajoute automatiquement le token
// ===========================================================
async function apiFetch(url, options = {}) {
    const token = localStorage.getItem("token");

    // pas de token → on renvoie vers /login direct
    if (!token) {
        window.location.href = "/login";
        return;
    }

    const headers = {
        "Content-Type": "application/json",
        ...(options.headers || {}),
        Authorization: `Bearer ${token}`
    };

    const res = await fetch(url, { ...options, headers });

    // 401 → token invalide / expiré
    if (res.status === 401) {
        localStorage.clear();
        window.location.href = "/login";
        return;
    }

    return res;
}

// ===========================================================
//  PAGE COMPTES DU CLIENT CONNECTÉ (TP6)
// ===========================================================
function clientAccountsPage() {
    return {
        client: null,
        accounts: [],
        totalBalance: 0,

        newAccount: {
            name: "",
            type: "",
            initialBalance: null
        },

        loading: true,
        error: null,
        formError: null,
        formSuccess: null,

        async init() {
            try {
                // 1) Récupérer le client depuis /me
                const meRes = await apiFetch("/api/auth/me");
                if (!meRes) return; // cas où apiFetch a déjà redirigé

                if (!meRes.ok) {
                    throw new Error("HTTP /me " + meRes.status);
                }

                // /me renvoie un ClientDTO : { id, firstName, lastName }
                this.client = await meRes.json();

                // 2) Charger les comptes
                await this.refreshAccounts();

            } catch (e) {
                console.error("Erreur chargement page comptes", e);
                this.error = "Impossible de charger les informations du client.";
            } finally {
                this.loading = false;
            }
        },

        async refreshAccounts() {
            this.formError = null;
            this.formSuccess = null;

            try {
                const res = await apiFetch("/api/accounts");
                if (!res) return;

                if (!res.ok) {
                    throw new Error("HTTP /api/accounts " + res.status);
                }

                const accounts = await res.json();

                this.accounts = accounts.map(a => ({
                    ...a,
                    balance: a.balance ?? 0
                }));

                this.totalBalance = this.accounts
                    .reduce((sum, a) => sum + Number(a.balance ?? 0), 0);

            } catch (e) {
                console.error("Erreur refresh accounts", e);
                this.error = "Impossible de charger les comptes.";
            }
        },

        async createAccount() {
            this.formError = null;
            this.formSuccess = null;

            if (!this.newAccount.name || !this.newAccount.type) {
                this.formError = "Nom et type obligatoires.";
                return;
            }

            try {
                const res = await apiFetch("/api/accounts", {
                    method: "POST",
                    body: JSON.stringify({
                        name: this.newAccount.name,
                        type: this.newAccount.type,
                        initialBalance: this.newAccount.initialBalance === null ||
                                         this.newAccount.initialBalance === ""
                                         ? 0
                                         : Number(this.newAccount.initialBalance)
                    })
                });

                if (!res) return;

                let body = {};
                try { body = await res.json(); } catch (_) {}

                if (!res.ok) {
                    this.formError = body.message || "Impossible de créer le compte.";
                    return;
                }

                this.formSuccess = "Compte créé avec succès.";
                this.resetForm();
                await this.refreshAccounts();

            } catch (e) {
                console.error("Erreur création compte", e);
                this.formError = "Erreur technique.";
            }
        },

        resetForm() {
            this.newAccount.name = "";
            this.newAccount.type = "";
            this.newAccount.initialBalance = null;
        },

        logout() {
            localStorage.clear();
            window.location.href = "/login";
        },

        // -------- Helpers d'affichage pour les badges --------
        badgeClassForType(type) {
            switch ((type || "").toUpperCase()) {
                case "COURANT":
                    return "bg-primary-subtle text-primary-emphasis border border-primary-subtle";
                case "LIVRET_A":
                    return "bg-success-subtle text-success-emphasis border border-success-subtle";
                case "PEA":
                    return "bg-info-subtle text-info-emphasis border border-info-subtle";
                case "EPARGNE":
                    return "bg-warning-subtle text-warning-emphasis border border-warning-subtle";
                default:
                    return "bg-secondary-subtle text-secondary-emphasis border border-secondary-subtle";
            }
        },

        labelForType(type) {
            switch ((type || "").toUpperCase()) {
                case "COURANT":
                    return "Compte courant";
                case "LIVRET_A":
                    return "Livret A";
                case "PEA":
                    return "PEA";
                case "EPARGNE":
                    return "Épargne";
                default:
                    return type || "Inconnu";
            }
        },

        badgeClassForBalance(balance) {
            const value = Number(balance ?? 0);
            if (value > 0) {
                return "bg-success-subtle text-success-emphasis border border-success-subtle";
            }
            if (value < 0) {
                return "bg-danger-subtle text-danger-emphasis border border-danger-subtle";
            }
            return "bg-secondary-subtle text-secondary-emphasis border border-secondary-subtle";
        },

        iconForBalance(balance) {
            const value = Number(balance ?? 0);
            if (value > 0) return "bi-arrow-up-right";
            if (value < 0) return "bi-arrow-down-right";
            return "bi-dash";
        }
    };
}



// ===========================================================
//  PAGE LOGIN (TP6)
// ===========================================================
function loginPage() {
    return {
        login: "",
        password: "",
        loading: false,
        error: null,

        async submit() {
            this.error = null;
            this.loading = true;

            try {
                const res = await fetch("/api/auth/login", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        login: this.login,
                        password: this.password
                    })
                });

                let body = {};
                try {
                    body = await res.json();
                } catch (_) {
                    // si pas de JSON, on laisse body = {}
                }

                if (!res.ok) {
                    this.error = body.message || "Identifiants incorrects";
                    return;
                }

                localStorage.setItem("token", body.token);
                localStorage.setItem("login", body.login);
                localStorage.setItem("clientId", body.clientId);

                window.location.href = "/accounts";

            } catch (e) {
                console.error("Erreur login", e);
                this.error = "Erreur technique lors de la connexion.";
            } finally {
                this.loading = false;
            }
        }
    };
}

function registerPage() {
    return {
        login: "",
        firstName: "",
        lastName: "",
        password: "",
        passwordConfirm: "",
        error: null,
        loading: false,

        async submit() {
            this.error = null;

            if (this.password !== this.passwordConfirm) {
                this.error = "Les mots de passe ne correspondent pas.";
                return;
            }

            this.loading = true;

            try {
                const res = await fetch("/api/auth/register", {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({
                        login: this.login,
                        firstName: this.firstName,
                        lastName: this.lastName,
                        password: this.password
                    })
                });

                let body = {};
                try { body = await res.json(); } catch (_) {}

                if (!res.ok) {
                    this.error = body.message || "Impossible de créer le compte.";
                    return;
                }

                // Enregistrer l’utilisateur comme dans /login
                localStorage.setItem("token", body.token);
                localStorage.setItem("login", body.login);
                localStorage.setItem("clientId", body.clientId);

                window.location.href = "/accounts";

            } catch (e) {
                console.error("Erreur register:", e);
                this.error = "Erreur technique lors de l'inscription.";
            } finally {
                this.loading = false;
            }
        }
    };
}

function stocksComponent() {
    return {
        stocks: [],
        loading: true,
        error: null,

        async init() {
            try {
                const res = await apiFetch("/api/stocks");
                if (!res) return; // redirection si non connecté

                if (!res.ok) {
                    throw new Error("HTTP /api/stocks " + res.status);
                }

                this.stocks = await res.json();

            } catch (e) {
                console.error("Erreur stocks", e);
                this.error = "Impossible de charger les cours de bourse.";
            } finally {
                this.loading = false;
            }
        },

        logout() {
            localStorage.clear();
            window.location.href = "/login";
        }
    };
}


// ===========================================================
//  INITIALISATION ALPINE.JS
// ===========================================================
document.addEventListener("alpine:init", () => {
    Alpine.data("loginPage", loginPage);
    Alpine.data("registerPage", registerPage);
    Alpine.data("clientAccountsPage", clientAccountsPage);
    Alpine.data("stocksComponent", stocksComponent); // 🟢 AJOUT OBLIGATOIRE
});
