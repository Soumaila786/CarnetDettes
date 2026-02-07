package bf.soumlankoande.carn_dett26.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.models.ClientDette;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ClientDetteAdapter extends RecyclerView.Adapter<ClientDetteAdapter.ClientDetteViewHolder> {

    private List<ClientDette> clientDettesList;
    private Context context;

    public ClientDetteAdapter(Context context, List<ClientDette> clientDettesList) {
        this.context = context;
        this.clientDettesList = clientDettesList;
    }

    @NonNull
    @Override
    public ClientDetteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_client, parent, false);
        return new ClientDetteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClientDetteViewHolder holder, int position) {
        ClientDette cd = clientDettesList.get(position);
        holder.tvNomClient.setText(cd.getClient().getNom());
        holder.tvTotalDette.setText(String.format("%.0f FCFA", cd.getTotalDette()));
    }

    @Override
    public int getItemCount() {
        return clientDettesList.size();
    }

    // Méthode pour mettre à jour la liste
    public void updateList(List<ClientDette> newList) {
        clientDettesList.clear();
        clientDettesList.addAll(newList);
        notifyDataSetChanged();
    }

    // ViewHolder
    static class ClientDetteViewHolder extends RecyclerView.ViewHolder {
        TextView tvNomClient, tvTotalDette;

        public ClientDetteViewHolder(@NonNull View itemView) {
            super(itemView);
           // tvNomClient = itemView.findViewById(R.id.tvNomClient);
            //tvTotalDette = itemView.findViewById(R.id.tvTotalDette);
        }
    }
}
