package com.wade.product.entity;

public enum MouvementType {
    ENTREE,          // approvisionnement
    SORTIE_VENTE,    // déduit automatiquement après une vente
    AJUSTEMENT,      // correction manuelle
    INVENTAIRE,      // résultat d'un inventaire
    RETOUR           // retour fournisseur ou client
}
