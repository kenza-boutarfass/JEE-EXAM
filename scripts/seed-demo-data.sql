-- Jeu de données synthétiques D-11 pour la base isolée bankcore_demo :
-- 3 agences, 10 conseillers (+ comptes démo 7 rôles), 300 clients, 300+ comptes et 1 000 opérations.
-- Script idempotent (peut être relancé sans doublon).

BEGIN;

-- 1. 3 agences
INSERT INTO agencies (code, name, city, active, created_at)
VALUES
    ('AG-MKN', 'Agence Meknes Centre', 'Meknes', TRUE, NOW()),
    ('AG-FES', 'Agence Fes Ville Nouvelle', 'Fes', TRUE, NOW()),
    ('AG-RBT', 'Agence Rabat Agdal', 'Rabat', TRUE, NOW())
ON CONFLICT (code) DO NOTHING;

-- 2. Produits bancaires de référence
INSERT INTO bank_products (code, name, product_type, base_rate_percent, active, created_at)
VALUES
    ('COMPTE-COURANT', 'Compte Courant Standard', 'CURRENT_ACCOUNT', 0.0000, TRUE, NOW()),
    ('COMPTE-EPARGNE', 'Compte Epargne BankCore', 'SAVINGS_ACCOUNT', 2.2500, TRUE, NOW()),
    ('CREDIT-CONSO', 'Credit Consommation', 'CREDIT', 6.0000, TRUE, NOW())
ON CONFLICT (code) DO NOTHING;

-- 3. 10 conseillers + comptes démo des 7 rôles
INSERT INTO bank_users (username, full_name, email, role, agency_id, active, created_at)
SELECT
    'conseiller-' || LPAD(g::text, 2, '0'),
    'Conseiller Demo ' || LPAD(g::text, 2, '0'),
    'conseiller' || LPAD(g::text, 2, '0') || '@bankcore.local',
    'CONSEILLER',
    (SELECT id FROM agencies ORDER BY id LIMIT 1 OFFSET ((g - 1) % 3)),
    TRUE,
    NOW()
FROM generate_series(1, 10) AS g
ON CONFLICT (username) DO NOTHING;

INSERT INTO bank_users (username, full_name, email, role, agency_id, active, created_at)
VALUES
    ('admin-demo', 'Admin BankCore', 'admin@bankcore.local', 'ADMIN', (SELECT id FROM agencies WHERE code = 'AG-MKN'), TRUE, NOW()),
    ('directeur-demo', 'Directeur Agence', 'directeur@bankcore.local', 'DIRECTEUR_AGENCE', (SELECT id FROM agencies WHERE code = 'AG-MKN'), TRUE, NOW()),
    ('analyste-demo', 'Analyste Risque', 'analyste@bankcore.local', 'ANALYSTE_RISQUE', (SELECT id FROM agencies WHERE code = 'AG-FES'), TRUE, NOW()),
    ('caissier-demo', 'Caissier Agence', 'caissier@bankcore.local', 'CAISSIER', (SELECT id FROM agencies WHERE code = 'AG-MKN'), TRUE, NOW()),
    ('comptable-demo', 'Comptable Siege', 'comptable@bankcore.local', 'COMPTABLE', (SELECT id FROM agencies WHERE code = 'AG-RBT'), TRUE, NOW()),
    ('client-demo', 'Client Demonstration', 'client@bankcore.local', 'CLIENT', (SELECT id FROM agencies WHERE code = 'AG-MKN'), TRUE, NOW())
ON CONFLICT (username) DO NOTHING;

-- 4. 300 clients synthétiques
INSERT INTO bank_clients (
    first_name, last_name, cin, monthly_net_income, income_currency,
    family_status, client_segment, status, created_at, updated_at, version
)
SELECT
    'ClientPrenom' || LPAD(g::text, 3, '0'),
    'ClientNom' || LPAD(g::text, 3, '0'),
    'DEMO' || LPAD(g::text, 4, '0'),
    (6000 + (g % 25) * 1000)::numeric(19,2),
    'MAD',
    CASE (g % 3) WHEN 0 THEN 'SINGLE' WHEN 1 THEN 'MARRIED' ELSE 'OTHER' END,
    CASE WHEN g % 5 = 0 THEN 'PREMIUM' ELSE 'STANDARD' END,
    'ACTIVE',
    NOW() - ((300 - g) || ' hours')::interval,
    NOW(),
    0
FROM generate_series(1, 300) AS g
ON CONFLICT (cin) DO NOTHING;

-- 5. Affectation portefeuille des 300 clients aux 10 conseillers
INSERT INTO client_portfolio_assignments (client_id, advisor_username, assigned_at)
SELECT
    c.id,
    'conseiller-' || LPAD((((ROW_NUMBER() OVER (ORDER BY c.id) - 1) % 10) + 1)::text, 2, '0'),
    NOW()
FROM bank_clients c
WHERE c.cin LIKE 'DEMO%'
ON CONFLICT (client_id) DO NOTHING;

-- 6. 300 comptes courants associés aux clients synthétiques
INSERT INTO bank_accounts (
    account_type, account_number, rib, balance_amount, balance_currency,
    status, client_id, overdraft_amount, overdraft_currency,
    created_at, version
)
SELECT
    'CURRENT',
    'BCDEMO' || LPAD(ROW_NUMBER() OVER (ORDER BY c.id)::text, 6, '0'),
    'MA0070000000000000' || LPAD(ROW_NUMBER() OVER (ORDER BY c.id)::text, 6, '0'),
    (15000 + ((ROW_NUMBER() OVER (ORDER BY c.id) % 20) * 2500))::numeric(19,2),
    'MAD',
    'ACTIVE',
    c.id,
    2000.00,
    'MAD',
    NOW(),
    0
FROM bank_clients c
WHERE c.cin LIKE 'DEMO%'
ON CONFLICT (account_number) DO NOTHING;

-- 7. 1 000 opérations synthétiques (insérées uniquement si < 1000 opérations déjà présentes)
DO $$
DECLARE
    existing_ops BIGINT;
BEGIN
    SELECT COUNT(*) INTO existing_ops FROM account_operations;
    IF existing_ops < 1000 THEN
        INSERT INTO account_operations (
            account_id, direction, amount, currency, description, occurred_at
        )
        SELECT
            a.id,
            CASE WHEN g % 3 = 0 THEN 'DEBIT' ELSE 'CREDIT' END,
            (100 + (g % 50) * 25)::numeric(19,2),
            'MAD',
            'Operation synthetique D-11 #' || g,
            NOW() - ((1000 - g) || ' minutes')::interval
        FROM generate_series(1, 1000 - existing_ops) AS g
        JOIN LATERAL (
            SELECT id
            FROM bank_accounts
            WHERE account_number LIKE 'BCDEMO%'
            ORDER BY id
            LIMIT 1 OFFSET ((g - 1) % 300)
        ) a ON TRUE;
    END IF;
END $$;

COMMIT;
