package com.example.gooshalaa;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.BaseAdapter;
import android.widget.Gallery;
import android.widget.GridView;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class gallery extends AppCompatActivity {

    GridView galleryGrid;
    int[] images = {
            R.drawable.galleryphoto1,
            R.drawable.galleryphoto2,
            R.drawable.galleryphoto3,
            R.drawable.galleryphoto4,
            R.drawable.galleryphoto5,
            R.drawable.banner1
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gallery);

        galleryGrid = findViewById(R.id.galleryGrid);
        galleryGrid.setAdapter(new GalleryAdapter());


        galleryGrid.setOnItemClickListener((parent, view, position, id) ->
                {
                    showFullImageDialog(images[position]);
                }
        );}


    private void showFullImageDialog(int imageResId){
        Dialog dialog = new Dialog(gallery.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dailog);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        ImageView fullImage = dialog.findViewById(R.id.fullImageView);
        fullImage.setImageResource(imageResId);


        dialog.show();
    }


    class GalleryAdapter extends BaseAdapter {


        @Override
        public int getCount() {
            return images.length;
        }


        @Override
        public Object getItem(int position) {
            return images[position];
        }


        @Override
        public long getItemId(int position) {
            return position;
        }


        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if(convertView==null){
                convertView = getLayoutInflater().inflate(R.layout.gallery_item,parent,false);
            }
            ImageView img = convertView.findViewById(R.id.galleryImage);
            img.setImageResource(images[position]);
            return convertView;
        }

    }
}