package bf.soumlankoande.carn_dett26.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.models.Client;

public class ClientAdapter extends RecyclerView.Adapter<ClientAdapter.ClientViewHolder> {

    private List<Client> clientList;
    private ClientActionListener listener;

    public ClientAdapter(List<Client> clientList) {
        this.clientList = clientList;
    }

    public interface ClientActionListener {
        void onEditClient(Client client);
        void onDeleteClient(Client client);
    }

    public void setListener(ClientActionListener listener) {
        this.listener = listener;
    }

    @Override
    public ClientViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_client, parent, false);
        return new ClientViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ClientViewHolder holder, int position) {
        Client client = clientList.get(position);
        holder.tvNom.setText(client.getNom());
        holder.tvTel.setText("Tel: "+client.getTelephone());
        holder.tvAdresse.setText(client.getAdresse());

        holder.imgEdit.setOnClickListener(v -> {
            if(listener != null) listener.onEditClient(client);
        });

        holder.imgDelete.setOnClickListener(v -> {
            if(listener != null) listener.onDeleteClient(client);
        });
    }

    @Override
    public int getItemCount() {
        return clientList.size();
    }

    public static class ClientViewHolder extends RecyclerView.ViewHolder {
        TextView tvNom, tvTel, tvAdresse;
        ImageView imgEdit, imgDelete;

        public ClientViewHolder(View itemView) {
            super(itemView);
            tvNom = itemView.findViewById(R.id.tvNom);
            tvTel = itemView.findViewById(R.id.tvTel);
            tvAdresse = itemView.findViewById(R.id.tvAdresse);
            imgEdit = itemView.findViewById(R.id.imgEdit);
            imgDelete = itemView.findViewById(R.id.imgDelete);
        }
    }
}
