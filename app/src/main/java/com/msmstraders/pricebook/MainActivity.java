package com.msmstraders.pricebook;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.security.MessageDigest;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int GREEN=Color.rgb(7,59,34), GREEN2=Color.rgb(8,122,53), GOLD=Color.rgb(246,201,40), CREAM=Color.rgb(255,253,245), INK=Color.rgb(23,51,35);
    private PriceDb db; private LinearLayout root, list; private EditText search; private TextView countLabel; private String filter="";
    private android.content.SharedPreferences prefs;

    @Override public void onCreate(Bundle b) { super.onCreate(b); getWindow().setStatusBarColor(GREEN); getWindow().setNavigationBarColor(GREEN); db=new PriceDb(this); prefs=getSharedPreferences("secure",MODE_PRIVATE); if(!prefs.contains("pin_hash")) setupPin(); else unlock(); }
    private GradientDrawable bg(int color,int stroke,int radius) { GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); if(stroke!=0)d.setStroke(2,stroke); return d; }
    private TextView text(String s,int size,int color,boolean bold) { TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t; }
    private int dp(float v) { return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
    private LinearLayout vertical() { LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout horizontal() { LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private LinearLayout.LayoutParams lp(int w,int h) { return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h)); }
    private void setupPin() {
        final EditText a=new EditText(this); a.setHint("নতুন ৬ ডিজিটের PIN"); a.setInputType(2); a.setSingleLine(true);
        final EditText b=new EditText(this); b.setHint("আবার PIN দিন"); b.setInputType(2); b.setSingleLine(true);
        LinearLayout box=vertical(); box.setPadding(dp(20),dp(8),dp(20),0); box.addView(a); box.addView(b);
        new AlertDialog.Builder(this).setTitle("M/S Ms Ma Traders – PIN সেট করুন").setMessage("অ্যাপ সুরক্ষিত রাখতে ৬ ডিজিটের PIN তৈরি করুন।").setView(box).setCancelable(false).setPositiveButton("সংরক্ষণ",(d,w)->{ String x=a.getText().toString(), y=b.getText().toString(); if(x.length()!=6||!x.equals(y)){ Toast.makeText(this,"দুটি PIN একই ৬ ডিজিটের হতে হবে",Toast.LENGTH_LONG).show(); setupPin(); } else { prefs.edit().putString("pin_hash",hash(x)).apply(); showHome(); } }).show();
    }
    private void unlock() {
        EditText pin=new EditText(this); pin.setHint("৬ ডিজিটের PIN"); pin.setInputType(2); pin.setSingleLine(true); pin.setPadding(dp(20),dp(12),dp(20),dp(12));
        new AlertDialog.Builder(this).setTitle("M/S Ms Ma Traders").setMessage("অ্যাপ খুলতে PIN দিন").setView(pin).setCancelable(false).setPositiveButton("খুলুন",(d,w)->{ if(hash(pin.getText().toString()).equals(prefs.getString("pin_hash",""))) showHome(); else { Toast.makeText(this,"ভুল PIN",Toast.LENGTH_SHORT).show(); unlock(); } }).show();
    }
    private String hash(String s) { try { byte[] b=MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8")); StringBuilder x=new StringBuilder(); for(byte v:b)x.append(String.format(Locale.US,"%02x",v)); return x.toString(); } catch(Exception e){return s;} }
    private void showHome() {
        root=vertical(); root.setBackgroundColor(CREAM); setContentView(root);
        LinearLayout header=vertical(); header.setPadding(dp(18),dp(16),dp(18),dp(16)); header.setBackground(bg(GREEN,0,dp(0)));
        LinearLayout top=horizontal(); TextView brand=text("M/S Ms Ma Traders",22,Color.WHITE,true); top.addView(brand,new LinearLayout.LayoutParams(0,dp(36),1)); Button settings=button("⚙",GREEN,GOLD); settings.setOnClickListener(v->settings()); top.addView(settings,lp(48,42)); header.addView(top);
        TextView sub=text("PRODUCT PRICE BOOK",12,GOLD,true); sub.setGravity(Gravity.CENTER); header.addView(sub); root.addView(header,lp(-1,-2));
        search=new EditText(this); search.setSingleLine(true); search.setTextSize(16); search.setHint("পণ্যের নাম, ব্র্যান্ড বা সাইজ খুঁজুন..."); search.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_menu_search,0,0,0); search.setPadding(dp(14),0,dp(14),0); search.setBackground(bg(Color.WHITE,GOLD,dp(28))); LinearLayout.LayoutParams sp=lp(-1,52); sp.setMargins(dp(14),dp(14),dp(14),dp(8)); root.addView(search,sp);
        LinearLayout row=horizontal(); row.setPadding(dp(16),dp(4),dp(16),dp(8)); countLabel=text("পণ্যের তালিকা",17,INK,true); row.addView(countLabel,new LinearLayout.LayoutParams(0,dp(36),1)); Button add=button("＋ নতুন পণ্য",GREEN,GOLD); add.setOnClickListener(v->editProduct(null)); row.addView(add,lp(-2,42)); root.addView(row);
        ScrollView sc=new ScrollView(this); list=vertical(); list.setPadding(dp(12),dp(4),dp(12),dp(24)); sc.addView(list); root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int before,int count){filter=s.toString(); refresh();} public void afterTextChanged(Editable e){}});
        refresh();
    }
    private Button button(String s,int fg,int bgc) { Button b=new Button(this); b.setText(s); b.setTextColor(fg==GREEN?Color.WHITE:GREEN); b.setTextSize(14); b.setAllCaps(false); b.setTypeface(Typeface.DEFAULT,Typeface.BOLD); b.setBackground(bg(bgc,GOLD,dp(24))); return b; }
    private void refresh() {
        if(list==null)return; list.removeAllViews(); List<Product> items=db.search(filter); countLabel.setText("পণ্যের তালিকা  •  "+items.size()+"টি");
        if(items.isEmpty()){ TextView empty=text(filter.isEmpty()?"এখনো কোনো পণ্য যোগ করা হয়নি।\n‘নতুন পণ্য’ বাটনে চাপ দিয়ে শুরু করুন।":"কোনো পণ্য পাওয়া যায়নি।",16,INK,false); empty.setGravity(Gravity.CENTER); empty.setPadding(dp(20),dp(50),dp(20),dp(50)); list.addView(empty); return; }
        for(Product p:items){ LinearLayout card=horizontal(); card.setPadding(dp(14),dp(12),dp(12),dp(12)); card.setBackground(bg(Color.WHITE,0xFFE5EBDD,dp(16))); LinearLayout.LayoutParams cp=lp(-1,-2); cp.setMargins(0,dp(5),0,dp(7)); list.addView(card,cp);
            LinearLayout info=vertical(); TextView name=text(p.name,17,INK,true); info.addView(name); String meta=(p.brand.isEmpty()?"":p.brand+"  •  ")+(p.size.isEmpty()?"":p.size+"  ")+(p.unit.isEmpty()?"":("/ "+p.unit)); if(!meta.trim().isEmpty())info.addView(text(meta,13,Color.DKGRAY,false)); if(!p.category.isEmpty())info.addView(text(p.category,11,GREEN2,false)); card.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            LinearLayout price=vertical(); price.setGravity(Gravity.CENTER); price.setPadding(dp(10),dp(8),dp(10),dp(8)); price.setBackground(bg(GREEN,0,dp(12))); TextView amount=text("৳ "+money(p.price),18,GOLD,true); amount.setGravity(Gravity.CENTER); price.addView(amount); TextView unit=text("/"+(p.unit.isEmpty()?"একক":p.unit),11,Color.WHITE,true); unit.setGravity(Gravity.CENTER); price.addView(unit); card.addView(price,lp(-2,-2)); card.setOnClickListener(v->editProduct(p)); card.setOnLongClickListener(v->{ new AlertDialog.Builder(this).setTitle("পণ্য মুছে ফেলবেন?").setMessage(p.name+" – "+p.size).setNegativeButton("না",null).setPositiveButton("মুছে ফেলুন",(d,w)->{db.delete(p.id);refresh();}).show(); return true; });
        }
    }
    private String money(double n){ if(n==(long)n)return String.format(Locale.US,"%,d",(long)n); return String.format(Locale.US,"%,.2f",n); }
    private void editProduct(Product old) {
        final Product p=old==null?new Product():old; LinearLayout form=vertical(); form.setPadding(dp(18),dp(4),dp(18),0);
        EditText name=field("পণ্যের নাম *",p.name); EditText brand=field("ব্র্যান্ড / কোম্পানি",p.brand); EditText size=field("সাইজ / পরিমাণ",p.size); EditText unit=field("একক (যেমন: পিস, ফুট, বস্তা)",p.unit); EditText price=field("দাম (৳) *",p.id==0?"":String.valueOf(p.price)); price.setInputType(8194); EditText category=field("ক্যাটাগরি (যেমন: সিমেন্ট, পাইপ)",p.category);
        form.addView(name);form.addView(brand);form.addView(size);form.addView(unit);form.addView(price);form.addView(category);
        ScrollView sv=new ScrollView(this);sv.addView(form);
        new AlertDialog.Builder(this).setTitle(old==null?"নতুন পণ্য যোগ করুন":"পণ্যের তথ্য পরিবর্তন").setView(sv).setNegativeButton("বাতিল",null).setPositiveButton("সংরক্ষণ",(d,w)->{String n=name.getText().toString().trim(), pr=price.getText().toString().trim(); if(n.isEmpty()||pr.isEmpty()){Toast.makeText(this,"পণ্যের নাম ও দাম লিখুন",Toast.LENGTH_SHORT).show();return;} try{p.name=n;p.brand=brand.getText().toString().trim();p.size=size.getText().toString().trim();p.unit=unit.getText().toString().trim();p.price=Double.parseDouble(pr.replace(",",""));p.category=category.getText().toString().trim();db.save(p);filter=""; if(search!=null)search.setText(""); refresh();}catch(Exception e){Toast.makeText(this,"সঠিক দাম লিখুন",Toast.LENGTH_SHORT).show();}}).show();
    }
    private EditText field(String hint,String value){ EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(15);e.setHint(hint);e.setText(value);e.setPadding(dp(12),dp(8),dp(12),dp(8));LinearLayout.LayoutParams p=lp(-1,50);p.setMargins(0,dp(3),0,dp(3));e.setLayoutParams(p);return e; }
    private void settings(){ new AlertDialog.Builder(this).setTitle("সেটিংস").setItems(new String[]{"৬ ডিজিটের PIN পরিবর্তন","অ্যাপ সম্পর্কে"},(d,which)->{if(which==0)changePin();else new AlertDialog.Builder(this).setTitle("M/S Ms Ma Traders").setMessage("অফলাইন Product Price Book\nভার্সন 1.0").setPositiveButton("ঠিক আছে",null).show();}).show(); }
    private void changePin(){ final EditText old=field("বর্তমান PIN","");old.setInputType(2);final EditText next=field("নতুন ৬ ডিজিটের PIN","");next.setInputType(2);LinearLayout box=vertical();box.setPadding(dp(16),0,dp(16),0);box.addView(old);box.addView(next);new AlertDialog.Builder(this).setTitle("PIN পরিবর্তন").setView(box).setNegativeButton("বাতিল",null).setPositiveButton("সংরক্ষণ",(d,w)->{if(!hash(old.getText().toString()).equals(prefs.getString("pin_hash",""))||next.getText().length()!=6){Toast.makeText(this,"বর্তমান PIN সঠিক দিন এবং নতুন PIN ৬ ডিজিটের দিন",Toast.LENGTH_LONG).show();return;}prefs.edit().putString("pin_hash",hash(next.getText().toString())).apply();Toast.makeText(this,"PIN পরিবর্তন হয়েছে",Toast.LENGTH_SHORT).show();}).show();}
}
