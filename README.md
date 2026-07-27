# DBackpack

**Sac de stockage portable additionnel**, par joueur, en GUI classique
(glisser-déposer normal, pas de restriction de slot) — persisté, YAML
local ou MySQL.

## Fonctionnalités

- **`/backpack`** (alias `/bp`, `/sac`) : ouvre ton sac personnel.
  Fonctionne comme un coffre : dépose, retire, réorganise librement.
- **`/backpack open <joueur>`** (admin) : consulte le sac d'un autre
  joueur (modération).
- **Sauvegarde automatique** à la fermeture de la fenêtre, et à la
  déconnexion en filet de sécurité.
- Taille configurable (9 à 54 slots, multiple de 9).

## Intégration DAPI

DBackpack **ne consomme ni ne fournit aucun service DAPI**
(`softdepend: [DAPI]` juste pour apparaître dans `/dapi list`) —
stockage personnel entièrement autonome.

## Commandes

| Commande | Description |
|---|---|
| `/backpack` | Ouvre ton sac. |
| `/backpack open <joueur>` | Consulte le sac d'un joueur (admin). |

## Permissions

| Permission | Défaut | Description |
|---|---|---|
| `dbackpack.use` | `true` | Ouvrir son propre sac. |
| `dbackpack.admin` | `op` | Consulter le sac d'un autre joueur. |

## Configuration (`config.yml`)

```yaml
storage:
  type: local   # local ou mysql

backpack:
  size: 27
```

## Limitation connue

Si un admin consulte le sac d'un joueur pendant que ce dernier ouvre
aussi le sien ailleurs (rare), la fermeture la plus tardive écrase
l'autre — pas de verrou multi-session, jugé disproportionné pour un
stockage personnel à cette échelle.

## Compiler le projet

Dépend de l'API Spigot 26.1.2 et, en `provided`, de DAPI :

```
cd ../DAPI && mvn install
cd ../DBackpack && mvn clean package
```

Voir [`libs/README.md`](libs/README.md) pour la mise en place de l'API Spigot.

## Roadmap / idées d'extension

- Plusieurs sacs par joueur (débloqués via permission ou achat DShop).

## Licence

MIT — voir [`LICENSE`](LICENSE).
