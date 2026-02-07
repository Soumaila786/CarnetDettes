package bf.soumlankoande.carn_dett26.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.models.Produit;

public class ProduitSelectionneAdapter extends RecyclerView.Adapter<ProduitSelectionneAdapter.ViewHolder> {

    public static class ProduitSelectionne {
        public Produit produit;
        public int quantite;
        public double montantLigne;

        public ProduitSelectionne(Produit produit, int quantite, double montantLigne) {
            this.produit = produit;
            this.quantite = quantite;
            this.montantLigne = montantLigne;
        }
    }

    private List<ProduitSelectionne> produits;
    private OnProduitDeleteListener listener;

    public interface OnProduitDeleteListener {
        void onDelete(int position);
    }

    public ProduitSelectionneAdapter(List<ProduitSelectionne> produits, OnProduitDeleteListener listener) {
        this.produits = produits;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_produit_selectionne, parent, false);
        return new ViewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProduitSelectionne ps = produits.get(position);
        holder.txtNom.setText(ps.produit.getNom());
        holder.txtQuantite.setText(String.valueOf(ps.quantite));
        holder.txtMontant.setText(String.format("%.2f", ps.montantLigne));
    }

    @Override
    public int getItemCount() {
        return produits.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNom, txtQuantite, txtMontant;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView, OnProduitDeleteListener listener) {
            super(itemView);
            txtNom = itemView.findViewById(R.id.txtNomProduit);
            txtQuantite = itemView.findViewById(R.id.txtQuantiteProduit);
            txtMontant = itemView.findViewById(R.id.txtMontantProduit);
            btnDelete = itemView.findViewById(R.id.btnRemoveProduit);

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDelete(getAdapterPosition());
                }
            });
        }
    }
}
