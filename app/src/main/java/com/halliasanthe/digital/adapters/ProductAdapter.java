package com.halliasanthe.digital.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.halliasanthe.digital.R;
import com.halliasanthe.digital.activities.ProductDetailActivity;
import com.halliasanthe.digital.models.Product;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final Context context;
    private List<Product> products = new ArrayList<>();
    private List<Product> filteredProducts = new ArrayList<>();

    public ProductAdapter(Context context) {
        this.context = context;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        filter("");
    }

    public void filter(String query) {
        List<Product> newList = new ArrayList<>();
        if (query.isEmpty()) {
            newList.addAll(products);
        } else {
            String lower = query.toLowerCase(Locale.getDefault()).trim();
            for (Product p : products) {
                if (p.getName().toLowerCase(Locale.getDefault()).contains(lower) ||
                        p.getCategory().toLowerCase(Locale.getDefault()).contains(lower) ||
                        (p.getDescription() != null && p.getDescription().toLowerCase(Locale.getDefault()).contains(lower))) {
                    newList.add(p);
                }
            }
        }

        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new ProductDiffCallback(this.filteredProducts, newList));
        this.filteredProducts = newList;
        diffResult.dispatchUpdatesTo(this);
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = filteredProducts.get(position);
        holder.bind(product);
    }

    @Override
    public int getItemCount() { return filteredProducts.size(); }

    public boolean isEmpty() { return filteredProducts.isEmpty(); }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName, productPrice, productCategory;
        CardView cardView;
        View stockBadge;

        public ProductViewHolder(View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImage);
            productName = itemView.findViewById(R.id.productName);
            productPrice = itemView.findViewById(R.id.productPrice);
            productCategory = itemView.findViewById(R.id.productCategory);
            cardView = itemView.findViewById(R.id.cardView);
            stockBadge = itemView.findViewById(R.id.stockBadge);
        }

        void bind(Product product) {
            Context context = itemView.getContext();
            productName.setText(product.getName());
            productPrice.setText(context.getString(R.string.price_format, product.getPrice()));
            productCategory.setText(product.getCategory());
            stockBadge.setVisibility(product.isInStock() ? View.VISIBLE : View.GONE);

            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(context)
                        .load(product.getImageUrl())
                        .placeholder(R.drawable.placeholder_product)
                        .transition(DrawableTransitionOptions.withCrossFade())
                        .centerCrop()
                        .into(productImage);
            } else {
                productImage.setImageResource(R.drawable.placeholder_product);
            }

            cardView.setOnClickListener(v -> {
                Intent intent = new Intent(context, ProductDetailActivity.class);
                intent.putExtra("product_id", product.getId());
                intent.putExtra("product_name", product.getName());
                intent.putExtra("product_price", product.getPrice());
                intent.putExtra("product_image", product.getImageUrl());
                intent.putExtra("product_category", product.getCategory());
                intent.putExtra("product_description", product.getDescription());
                intent.putExtra("seller_name", product.getSellerName());
                intent.putExtra("seller_phone", product.getSellerPhone());
                intent.putExtra("in_stock", product.isInStock());
                context.startActivity(intent);
            });
        }
    }

    private static class ProductDiffCallback extends DiffUtil.Callback {
        private final List<Product> oldList;
        private final List<Product> newList;

        ProductDiffCallback(List<Product> oldList, List<Product> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override
        public int getOldListSize() { return oldList.size(); }
        @Override
        public int getNewListSize() { return newList.size(); }

        @Override
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            return Objects.equals(oldList.get(oldItemPosition).getId(), newList.get(newItemPosition).getId());
        }

        @Override
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            Product oldP = oldList.get(oldItemPosition);
            Product newP = newList.get(newItemPosition);
            return Objects.equals(oldP.getName(), newP.getName()) &&
                    oldP.getPrice() == newP.getPrice() &&
                    oldP.isInStock() == newP.isInStock() &&
                    Objects.equals(oldP.getImageUrl(), newP.getImageUrl());
        }
    }
}
