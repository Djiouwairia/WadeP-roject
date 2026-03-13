package com.wade.product.dto;

import com.wade.product.entity.MouvementType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ProductDtos {

    public static class CreateCategorieRequest {
        private String nom;
        private Long boutiqueId;
        private String description;

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public Long getBoutiqueId() {
            return boutiqueId;
        }

        public void setBoutiqueId(Long boutiqueId) {
            this.boutiqueId = boutiqueId;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }

    public static class CreateProduitRequest {
        private String nom;
        private Long boutiqueId;
        private Long categorieId;
        private BigDecimal prixAchat;
        private BigDecimal prixVente;
        private String description;
        private String imageUrl;
        private String codeBarre;
        private int quantiteInitiale;
        private int quantiteMinAlerte;

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public Long getBoutiqueId() {
            return boutiqueId;
        }

        public void setBoutiqueId(Long boutiqueId) {
            this.boutiqueId = boutiqueId;
        }

        public Long getCategorieId() {
            return categorieId;
        }

        public void setCategorieId(Long categorieId) {
            this.categorieId = categorieId;
        }

        public BigDecimal getPrixAchat() {
            return prixAchat;
        }

        public void setPrixAchat(BigDecimal prixAchat) {
            this.prixAchat = prixAchat;
        }

        public BigDecimal getPrixVente() {
            return prixVente;
        }

        public void setPrixVente(BigDecimal prixVente) {
            this.prixVente = prixVente;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public String getCodeBarre() {
            return codeBarre;
        }

        public void setCodeBarre(String codeBarre) {
            this.codeBarre = codeBarre;
        }

        public int getQuantiteInitiale() {
            return quantiteInitiale;
        }

        public void setQuantiteInitiale(int quantiteInitiale) {
            this.quantiteInitiale = quantiteInitiale;
        }

        public int getQuantiteMinAlerte() {
            return quantiteMinAlerte;
        }

        public void setQuantiteMinAlerte(int quantiteMinAlerte) {
            this.quantiteMinAlerte = quantiteMinAlerte;
        }
    }

    public static class UpdateProduitRequest {
        private String nom;
        private Long categorieId;
        private BigDecimal prixAchat;
        private BigDecimal prixVente;
        private String description;
        private String imageUrl;
        private String codeBarre;

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public Long getCategorieId() {
            return categorieId;
        }

        public void setCategorieId(Long categorieId) {
            this.categorieId = categorieId;
        }

        public BigDecimal getPrixAchat() {
            return prixAchat;
        }

        public void setPrixAchat(BigDecimal prixAchat) {
            this.prixAchat = prixAchat;
        }

        public BigDecimal getPrixVente() {
            return prixVente;
        }

        public void setPrixVente(BigDecimal prixVente) {
            this.prixVente = prixVente;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public String getCodeBarre() {
            return codeBarre;
        }

        public void setCodeBarre(String codeBarre) {
            this.codeBarre = codeBarre;
        }
    }

    public static class MouvementStockRequest {
        private Long produitId;
        private Long boutiqueId;
        private MouvementType type;
        private int quantite;
        private String motif;
        private Long referenceVente;
        private Long userId;

        public Long getProduitId() {
            return produitId;
        }

        public void setProduitId(Long produitId) {
            this.produitId = produitId;
        }

        public Long getBoutiqueId() {
            return boutiqueId;
        }

        public void setBoutiqueId(Long boutiqueId) {
            this.boutiqueId = boutiqueId;
        }

        public MouvementType getType() {
            return type;
        }

        public void setType(MouvementType type) {
            this.type = type;
        }

        public int getQuantite() {
            return quantite;
        }

        public void setQuantite(int quantite) {
            this.quantite = quantite;
        }

        public String getMotif() {
            return motif;
        }

        public void setMotif(String motif) {
            this.motif = motif;
        }

        public Long getReferenceVente() {
            return referenceVente;
        }

        public void setReferenceVente(Long referenceVente) {
            this.referenceVente = referenceVente;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }
    }

    public static class AjustementStockRequest {
        private Long boutiqueId;
        private Long userId;
        private List<AjustementItem> items;

        public Long getBoutiqueId() {
            return boutiqueId;
        }

        public void setBoutiqueId(Long boutiqueId) {
            this.boutiqueId = boutiqueId;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public List<AjustementItem> getItems() {
            return items;
        }

        public void setItems(List<AjustementItem> items) {
            this.items = items;
        }
    }

    public static class AjustementItem {
        private Long produitId;
        private int nouvelleQuantite;
        private String motif;

        public Long getProduitId() {
            return produitId;
        }

        public void setProduitId(Long produitId) {
            this.produitId = produitId;
        }

        public int getNouvelleQuantite() {
            return nouvelleQuantite;
        }

        public void setNouvelleQuantite(int nouvelleQuantite) {
            this.nouvelleQuantite = nouvelleQuantite;
        }

        public String getMotif() {
            return motif;
        }

        public void setMotif(String motif) {
            this.motif = motif;
        }
    }

    public static class CategorieResponse {
        private Long id;
        private String nom;
        private Long boutiqueId;
        private String description;
        private LocalDateTime createdAt;

        public CategorieResponse() {
        }

        public CategorieResponse(Long id, String nom, Long boutiqueId, String description, LocalDateTime createdAt) {
            this.id = id;
            this.nom = nom;
            this.boutiqueId = boutiqueId;
            this.description = description;
            this.createdAt = createdAt;
        }

        public static CategorieResponseBuilder builder() {
            return new CategorieResponseBuilder();
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public Long getBoutiqueId() {
            return boutiqueId;
        }

        public void setBoutiqueId(Long boutiqueId) {
            this.boutiqueId = boutiqueId;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public static class CategorieResponseBuilder {
            private Long id;
            private String nom;
            private Long boutiqueId;
            private String description;
            private LocalDateTime createdAt;

            public CategorieResponseBuilder id(Long id) {
                this.id = id;
                return this;
            }

            public CategorieResponseBuilder nom(String nom) {
                this.nom = nom;
                return this;
            }

            public CategorieResponseBuilder boutiqueId(Long boutiqueId) {
                this.boutiqueId = boutiqueId;
                return this;
            }

            public CategorieResponseBuilder description(String description) {
                this.description = description;
                return this;
            }

            public CategorieResponseBuilder createdAt(LocalDateTime createdAt) {
                this.createdAt = createdAt;
                return this;
            }

            public CategorieResponse build() {
                return new CategorieResponse(id, nom, boutiqueId, description, createdAt);
            }
        }
    }

    public static class StockInfo {
        private Long id;
        private int quantite;
        private int quantiteMinAlerte;
        private boolean enAlerte;
        private boolean enRupture;
        private LocalDateTime derniereMiseAJour;

        public StockInfo() {
        }

        public StockInfo(Long id, int quantite, int quantiteMinAlerte, boolean enAlerte, boolean enRupture,
                LocalDateTime derniereMiseAJour) {
            this.id = id;
            this.quantite = quantite;
            this.quantiteMinAlerte = quantiteMinAlerte;
            this.enAlerte = enAlerte;
            this.enRupture = enRupture;
            this.derniereMiseAJour = derniereMiseAJour;
        }

        public static StockInfoBuilder builder() {
            return new StockInfoBuilder();
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public int getQuantite() {
            return quantite;
        }

        public void setQuantite(int quantite) {
            this.quantite = quantite;
        }

        public int getQuantiteMinAlerte() {
            return quantiteMinAlerte;
        }

        public void setQuantiteMinAlerte(int quantiteMinAlerte) {
            this.quantiteMinAlerte = quantiteMinAlerte;
        }

        public boolean isEnAlerte() {
            return enAlerte;
        }

        public void setEnAlerte(boolean enAlerte) {
            this.enAlerte = enAlerte;
        }

        public boolean isEnRupture() {
            return enRupture;
        }

        public void setEnRupture(boolean enRupture) {
            this.enRupture = enRupture;
        }

        public LocalDateTime getDerniereMiseAJour() {
            return derniereMiseAJour;
        }

        public void setDerniereMiseAJour(LocalDateTime derniereMiseAJour) {
            this.derniereMiseAJour = derniereMiseAJour;
        }

        public static class StockInfoBuilder {
            private Long id;
            private int quantite;
            private int quantiteMinAlerte;
            private boolean enAlerte;
            private boolean enRupture;
            private LocalDateTime derniereMiseAJour;

            public StockInfoBuilder id(Long id) {
                this.id = id;
                return this;
            }

            public StockInfoBuilder quantite(int quantite) {
                this.quantite = quantite;
                return this;
            }

            public StockInfoBuilder quantiteMinAlerte(int quantiteMinAlerte) {
                this.quantiteMinAlerte = quantiteMinAlerte;
                return this;
            }

            public StockInfoBuilder enAlerte(boolean enAlerte) {
                this.enAlerte = enAlerte;
                return this;
            }

            public StockInfoBuilder enRupture(boolean enRupture) {
                this.enRupture = enRupture;
                return this;
            }

            public StockInfoBuilder derniereMiseAJour(LocalDateTime derniereMiseAJour) {
                this.derniereMiseAJour = derniereMiseAJour;
                return this;
            }

            public StockInfo build() {
                return new StockInfo(id, quantite, quantiteMinAlerte, enAlerte, enRupture, derniereMiseAJour);
            }
        }
    }

    public static class ProduitResponse {
        private Long id;
        private String nom;
        private CategorieResponse categorie;
        private Long boutiqueId;
        private BigDecimal prixAchat;
        private BigDecimal prixVente;
        private BigDecimal margePercent;
        private String description;
        private String imageUrl;
        private String codeBarre;
        private boolean actif;
        private StockInfo stock;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public ProduitResponse() {
        }

        public ProduitResponse(Long id, String nom, CategorieResponse categorie, Long boutiqueId, BigDecimal prixAchat,
                BigDecimal prixVente, BigDecimal margePercent, String description, String imageUrl, String codeBarre,
                boolean actif, StockInfo stock, LocalDateTime createdAt, LocalDateTime updatedAt) {
            this.id = id;
            this.nom = nom;
            this.categorie = categorie;
            this.boutiqueId = boutiqueId;
            this.prixAchat = prixAchat;
            this.prixVente = prixVente;
            this.margePercent = margePercent;
            this.description = description;
            this.imageUrl = imageUrl;
            this.codeBarre = codeBarre;
            this.actif = actif;
            this.stock = stock;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        public static ProduitResponseBuilder builder() {
            return new ProduitResponseBuilder();
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public CategorieResponse getCategorie() {
            return categorie;
        }

        public void setCategorie(CategorieResponse categorie) {
            this.categorie = categorie;
        }

        public Long getBoutiqueId() {
            return boutiqueId;
        }

        public void setBoutiqueId(Long boutiqueId) {
            this.boutiqueId = boutiqueId;
        }

        public BigDecimal getPrixAchat() {
            return prixAchat;
        }

        public void setPrixAchat(BigDecimal prixAchat) {
            this.prixAchat = prixAchat;
        }

        public BigDecimal getPrixVente() {
            return prixVente;
        }

        public void setPrixVente(BigDecimal prixVente) {
            this.prixVente = prixVente;
        }

        public BigDecimal getMargePercent() {
            return margePercent;
        }

        public void setMargePercent(BigDecimal margePercent) {
            this.margePercent = margePercent;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public String getCodeBarre() {
            return codeBarre;
        }

        public void setCodeBarre(String codeBarre) {
            this.codeBarre = codeBarre;
        }

        public boolean isActif() {
            return actif;
        }

        public void setActif(boolean actif) {
            this.actif = actif;
        }

        public StockInfo getStock() {
            return stock;
        }

        public void setStock(StockInfo stock) {
            this.stock = stock;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public LocalDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }

        public static class ProduitResponseBuilder {
            private Long id;
            private String nom;
            private CategorieResponse categorie;
            private Long boutiqueId;
            private BigDecimal prixAchat;
            private BigDecimal prixVente;
            private BigDecimal margePercent;
            private String description;
            private String imageUrl;
            private String codeBarre;
            private boolean actif;
            private StockInfo stock;
            private LocalDateTime createdAt;
            private LocalDateTime updatedAt;

            public ProduitResponseBuilder id(Long id) {
                this.id = id;
                return this;
            }

            public ProduitResponseBuilder nom(String nom) {
                this.nom = nom;
                return this;
            }

            public ProduitResponseBuilder categorie(CategorieResponse categorie) {
                this.categorie = categorie;
                return this;
            }

            public ProduitResponseBuilder boutiqueId(Long boutiqueId) {
                this.boutiqueId = boutiqueId;
                return this;
            }

            public ProduitResponseBuilder prixAchat(BigDecimal prixAchat) {
                this.prixAchat = prixAchat;
                return this;
            }

            public ProduitResponseBuilder prixVente(BigDecimal prixVente) {
                this.prixVente = prixVente;
                return this;
            }

            public ProduitResponseBuilder margePercent(BigDecimal margePercent) {
                this.margePercent = margePercent;
                return this;
            }

            public ProduitResponseBuilder description(String description) {
                this.description = description;
                return this;
            }

            public ProduitResponseBuilder imageUrl(String imageUrl) {
                this.imageUrl = imageUrl;
                return this;
            }

            public ProduitResponseBuilder codeBarre(String codeBarre) {
                this.codeBarre = codeBarre;
                return this;
            }

            public ProduitResponseBuilder actif(boolean actif) {
                this.actif = actif;
                return this;
            }

            public ProduitResponseBuilder stock(StockInfo stock) {
                this.stock = stock;
                return this;
            }

            public ProduitResponseBuilder createdAt(LocalDateTime createdAt) {
                this.createdAt = createdAt;
                return this;
            }

            public ProduitResponseBuilder updatedAt(LocalDateTime updatedAt) {
                this.updatedAt = updatedAt;
                return this;
            }

            public ProduitResponse build() {
                return new ProduitResponse(id, nom, categorie, boutiqueId, prixAchat, prixVente, margePercent,
                        description, imageUrl, codeBarre, actif, stock, createdAt, updatedAt);
            }
        }
    }

    public static class MouvementResponse {
        private Long id;
        private Long produitId;
        private String produitNom;
        private Long boutiqueId;
        private MouvementType type;
        private int quantite;
        private int quantiteAvant;
        private int quantiteApres;
        private String motif;
        private Long referenceVente;
        private LocalDateTime createdAt;

        public MouvementResponse() {
        }

        public MouvementResponse(Long id, Long produitId, String produitNom, Long boutiqueId, MouvementType type,
                int quantite, int quantiteAvant, int quantiteApres, String motif, Long referenceVente,
                LocalDateTime createdAt) {
            this.id = id;
            this.produitId = produitId;
            this.produitNom = produitNom;
            this.boutiqueId = boutiqueId;
            this.type = type;
            this.quantite = quantite;
            this.quantiteAvant = quantiteAvant;
            this.quantiteApres = quantiteApres;
            this.motif = motif;
            this.referenceVente = referenceVente;
            this.createdAt = createdAt;
        }

        public static MouvementResponseBuilder builder() {
            return new MouvementResponseBuilder();
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getProduitId() {
            return produitId;
        }

        public void setProduitId(Long produitId) {
            this.produitId = produitId;
        }

        public String getProduitNom() {
            return produitNom;
        }

        public void setProduitNom(String produitNom) {
            this.produitNom = produitNom;
        }

        public Long getBoutiqueId() {
            return boutiqueId;
        }

        public void setBoutiqueId(Long boutiqueId) {
            this.boutiqueId = boutiqueId;
        }

        public MouvementType getType() {
            return type;
        }

        public void setType(MouvementType type) {
            this.type = type;
        }

        public int getQuantite() {
            return quantite;
        }

        public void setQuantite(int quantite) {
            this.quantite = quantite;
        }

        public int getQuantiteAvant() {
            return quantiteAvant;
        }

        public void setQuantiteAvant(int quantiteAvant) {
            this.quantiteAvant = quantiteAvant;
        }

        public int getQuantiteApres() {
            return quantiteApres;
        }

        public void setQuantiteApres(int quantiteApres) {
            this.quantiteApres = quantiteApres;
        }

        public String getMotif() {
            return motif;
        }

        public void setMotif(String motif) {
            this.motif = motif;
        }

        public Long getReferenceVente() {
            return referenceVente;
        }

        public void setReferenceVente(Long referenceVente) {
            this.referenceVente = referenceVente;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public static class MouvementResponseBuilder {
            private Long id;
            private Long produitId;
            private String produitNom;
            private Long boutiqueId;
            private MouvementType type;
            private int quantite;
            private int quantiteAvant;
            private int quantiteApres;
            private String motif;
            private Long referenceVente;
            private LocalDateTime createdAt;

            public MouvementResponseBuilder id(Long id) {
                this.id = id;
                return this;
            }

            public MouvementResponseBuilder produitId(Long produitId) {
                this.produitId = produitId;
                return this;
            }

            public MouvementResponseBuilder produitNom(String produitNom) {
                this.produitNom = produitNom;
                return this;
            }

            public MouvementResponseBuilder boutiqueId(Long boutiqueId) {
                this.boutiqueId = boutiqueId;
                return this;
            }

            public MouvementResponseBuilder type(MouvementType type) {
                this.type = type;
                return this;
            }

            public MouvementResponseBuilder quantite(int quantite) {
                this.quantite = quantite;
                return this;
            }

            public MouvementResponseBuilder quantiteAvant(int quantiteAvant) {
                this.quantiteAvant = quantiteAvant;
                return this;
            }

            public MouvementResponseBuilder quantiteApres(int quantiteApres) {
                this.quantiteApres = quantiteApres;
                return this;
            }

            public MouvementResponseBuilder motif(String motif) {
                this.motif = motif;
                return this;
            }

            public MouvementResponseBuilder referenceVente(Long referenceVente) {
                this.referenceVente = referenceVente;
                return this;
            }

            public MouvementResponseBuilder createdAt(LocalDateTime createdAt) {
                this.createdAt = createdAt;
                return this;
            }

            public MouvementResponse build() {
                return new MouvementResponse(id, produitId, produitNom, boutiqueId, type, quantite, quantiteAvant,
                        quantiteApres, motif, referenceVente, createdAt);
            }
        }
    }

    public static class StockDashboardResponse {
        private long totalProduits;
        private long produitsActifs;
        private long produitsEnAlerte;
        private long produitsEnRupture;
        private List<ProduitResponse> alertes;

        public StockDashboardResponse() {
        }

        public StockDashboardResponse(long totalProduits, long produitsActifs, long produitsEnAlerte,
                long produitsEnRupture, List<ProduitResponse> alertes) {
            this.totalProduits = totalProduits;
            this.produitsActifs = produitsActifs;
            this.produitsEnAlerte = produitsEnAlerte;
            this.produitsEnRupture = produitsEnRupture;
            this.alertes = alertes;
        }

        public static StockDashboardResponseBuilder builder() {
            return new StockDashboardResponseBuilder();
        }

        public long getTotalProduits() {
            return totalProduits;
        }

        public void setTotalProduits(long totalProduits) {
            this.totalProduits = totalProduits;
        }

        public long getProduitsActifs() {
            return produitsActifs;
        }

        public void setProduitsActifs(long produitsActifs) {
            this.produitsActifs = produitsActifs;
        }

        public long getProduitsEnAlerte() {
            return produitsEnAlerte;
        }

        public void setProduitsEnAlerte(long produitsEnAlerte) {
            this.produitsEnAlerte = produitsEnAlerte;
        }

        public long getProduitsEnRupture() {
            return produitsEnRupture;
        }

        public void setProduitsEnRupture(long produitsEnRupture) {
            this.produitsEnRupture = produitsEnRupture;
        }

        public List<ProduitResponse> getAlertes() {
            return alertes;
        }

        public void setAlertes(List<ProduitResponse> alertes) {
            this.alertes = alertes;
        }

        public static class StockDashboardResponseBuilder {
            private long totalProduits;
            private long produitsActifs;
            private long produitsEnAlerte;
            private long produitsEnRupture;
            private List<ProduitResponse> alertes;

            public StockDashboardResponseBuilder totalProduits(long totalProduits) {
                this.totalProduits = totalProduits;
                return this;
            }

            public StockDashboardResponseBuilder produitsActifs(long produitsActifs) {
                this.produitsActifs = produitsActifs;
                return this;
            }

            public StockDashboardResponseBuilder produitsEnAlerte(long produitsEnAlerte) {
                this.produitsEnAlerte = produitsEnAlerte;
                return this;
            }

            public StockDashboardResponseBuilder produitsEnRupture(long produitsEnRupture) {
                this.produitsEnRupture = produitsEnRupture;
                return this;
            }

            public StockDashboardResponseBuilder alertes(List<ProduitResponse> alertes) {
                this.alertes = alertes;
                return this;
            }

            public StockDashboardResponse build() {
                return new StockDashboardResponse(totalProduits, produitsActifs, produitsEnAlerte, produitsEnRupture,
                        alertes);
            }
        }
    }

    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;
        private LocalDateTime timestamp;

        public ApiResponse() {
        }

        public ApiResponse(boolean success, String message, T data, LocalDateTime timestamp) {
            this.success = success;
            this.message = message;
            this.data = data;
            this.timestamp = timestamp;
        }

        public static <T> ApiResponseBuilder<T> builder() {
            return new ApiResponseBuilder<>();
        }

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public T getData() {
            return data;
        }

        public void setData(T data) {
            this.data = data;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }

        public static <T> ApiResponse<T> ok(String message, T data) {
            return ApiResponse.<T>builder().success(true).message(message).data(data).timestamp(LocalDateTime.now())
                    .build();
        }

        public static <T> ApiResponse<T> ok(T data) {
            return ok("Succès", data);
        }

        public static <T> ApiResponse<T> error(String message) {
            return ApiResponse.<T>builder().success(false).message(message).timestamp(LocalDateTime.now()).build();
        }

        public static class ApiResponseBuilder<T> {
            private boolean success;
            private String message;
            private T data;
            private LocalDateTime timestamp;

            public ApiResponseBuilder<T> success(boolean success) {
                this.success = success;
                return this;
            }

            public ApiResponseBuilder<T> message(String message) {
                this.message = message;
                return this;
            }

            public ApiResponseBuilder<T> data(T data) {
                this.data = data;
                return this;
            }

            public ApiResponseBuilder<T> timestamp(LocalDateTime timestamp) {
                this.timestamp = timestamp;
                return this;
            }

            public ApiResponse<T> build() {
                return new ApiResponse<>(success, message, data, timestamp);
            }
        }
    }

    public static class PageResponse<T> {
        private List<T> content;
        private int page, size, totalPages;
        private long totalElements;
        private boolean last;

        public PageResponse() {
        }

        public PageResponse(List<T> content, int page, int size, int totalPages, long totalElements, boolean last) {
            this.content = content;
            this.page = page;
            this.size = size;
            this.totalPages = totalPages;
            this.totalElements = totalElements;
            this.last = last;
        }

        public static <T> PageResponseBuilder<T> builder() {
            return new PageResponseBuilder<>();
        }

        public List<T> getContent() {
            return content;
        }

        public void setContent(List<T> content) {
            this.content = content;
        }

        public int getPage() {
            return page;
        }

        public void setPage(int page) {
            this.page = page;
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }

        public long getTotalElements() {
            return totalElements;
        }

        public void setTotalElements(long totalElements) {
            this.totalElements = totalElements;
        }

        public boolean isLast() {
            return last;
        }

        public void setLast(boolean last) {
            this.last = last;
        }

        public static class PageResponseBuilder<T> {
            private List<T> content;
            private int page, size, totalPages;
            private long totalElements;
            private boolean last;

            public PageResponseBuilder<T> content(List<T> content) {
                this.content = content;
                return this;
            }

            public PageResponseBuilder<T> page(int page) {
                this.page = page;
                return this;
            }

            public PageResponseBuilder<T> size(int size) {
                this.size = size;
                return this;
            }

            public PageResponseBuilder<T> totalPages(int totalPages) {
                this.totalPages = totalPages;
                return this;
            }

            public PageResponseBuilder<T> totalElements(long totalElements) {
                this.totalElements = totalElements;
                return this;
            }

            public PageResponseBuilder<T> last(boolean last) {
                this.last = last;
                return this;
            }

            public PageResponse<T> build() {
                return new PageResponse<>(content, page, size, totalPages, totalElements, last);
            }
        }
    }
}
