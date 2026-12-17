package com.nijo.padanguts.data;

import com.nijo.padanguts.R;
import com.nijo.padanguts.model.CartItem;
import com.nijo.padanguts.model.DishItem;
import com.nijo.padanguts.model.OrderRecord;
import com.nijo.padanguts.model.PromoItem;
import com.nijo.padanguts.model.UserAccount;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Repository data in-memory untuk RM Padang Ni Jo.
 */
public class PadangRepository {

    public static class AuthResult {
        public final UserAccount account;
        public final String errorMessage;

        public AuthResult(UserAccount account, String errorMessage) {
            this.account = account;
            this.errorMessage = errorMessage;
        }
    }

    public static class PromoDiscountResult {
        public final int discountAmount;
        public final String promoTitle;

        public PromoDiscountResult(int discountAmount, String promoTitle) {
            this.discountAmount = discountAmount;
            this.promoTitle = promoTitle;
        }
    }

    private static PadangRepository instance;
    private final List<UserAccount> accounts = new ArrayList<>();
    private final List<DishItem> dishList = new ArrayList<>();
    private final List<PromoItem> promoList = new ArrayList<>();
    private final List<CartItem> cartList = new ArrayList<>();
    private final List<OrderRecord> orderHistory = new ArrayList<>();
    private int orderCounter = 201;

    private PadangRepository() {
        seedAccounts();
        seedDishes();
        seedPromos();
        seedSampleOrder();
    }

    public static synchronized PadangRepository getInstance() {
        if (instance == null) {
            instance = new PadangRepository();
        }
        return instance;
    }

    private void seedAccounts() {
        accounts.add(new UserAccount("Uni Ni Jo (Admin)", "admin", "admin123", "Admin"));
        accounts.add(new UserAccount("Pelanggan Ni Jo", "user", "user123", "User"));
    }

    private void seedDishes() {
        dishList.add(new DishItem("D01", "Rendang Daging Sapi", "Lauk Utama",
                "Rendang daging sapi empuk dimasak dengan santan dan rempah Minang asli",
                28000, true, R.drawable.img_padang_rendang));
        dishList.add(new DishItem("D02", "Ayam Pop Ni Jo", "Lauk Utama",
                "Ayam kampung gurih khas Bukittinggi lengkap dengan sambal tomat segar",
                24000, true, R.drawable.img_padang_ayampop));
        dishList.add(new DishItem("D03", "Dendeng Batokok Lado Mudo", "Lauk Utama",
                "Irisan daging sapi renyah disiram sambal cabai hijau dan bawang merah",
                30000, true, R.drawable.img_padang_dendeng));
        dishList.add(new DishItem("D04", "Gulai Tunjang Kikil", "Lauk Utama",
                "Tunjang sapi lembut berkuah gulai kuning kental kaya rempah",
                27000, true, R.drawable.img_padang_gulai));
        dishList.add(new DishItem("D05", "Sayur Nangka & Daun Singkong", "Sayur & Sambal",
                "Gulai nangka muda, daun singkong rebus, dan sambal lado ijo khas Ni Jo",
                12000, true, R.drawable.img_padang_sayur));
        dishList.add(new DishItem("D06", "Nasi Putih Hangat", "Sayur & Sambal",
                "Nasi putih pulen hangat siap menemani lauk pilihan Anda",
                8000, true, R.drawable.img_padang_sayur));
        dishList.add(new DishItem("D07", "Es Teh Talua Ni Jo", "Minuman",
                "Teh tarik khas Minang kocok lembut dengan aroma jeruk nipis",
                15000, true, R.drawable.img_padang_tehtalua));
        dishList.add(new DishItem("D08", "Es Teh Manis Kampuang", "Minuman",
                "Teh melati dingin manis penyegar setelah santap hidangan Padang",
                8000, true, R.drawable.img_padang_tehtalua));
    }

    private void seedPromos() {
        promoList.add(new PromoItem(
                "PR01",
                "Hemat 15% Paket Rendang Sapi + Es Teh Talua",
                PromoItem.TYPE_COMBO,
                15,
                "D01",
                "D07",
                0,
                "Berlaku Setiap Hari",
                true
        ));
        promoList.add(new PromoItem(
                "PR02",
                "Diskon Rombongan 10% (Min. Belanja Rp 80.000)",
                PromoItem.TYPE_MIN_SPEND,
                10,
                null,
                null,
                80000,
                "13 - 20 Desember 2026",
                true
        ));
    }

    private void seedSampleOrder() {
        orderHistory.add(new OrderRecord(
                "NJ-200",
                "rizky",
                "Rizky Pratama",
                "Makan di Tempat (Hidang)",
                "1x Rendang Daging Sapi, 1x Nasi Putih Hangat, 1x Es Teh Talua Ni Jo",
                6450,
                44550,
                "Selesai"
        ));
    }

    public String registerAccount(String fullName, String username, String password, String status) {
        for (UserAccount acc : accounts) {
            if (acc.getUsername().equalsIgnoreCase(username)) {
                return "Username '" + username + "' sudah digunakan!";
            }
        }
        accounts.add(new UserAccount(fullName, username, password, status));
        return null;
    }

    public AuthResult authenticate(String username, String password, String status) {
        UserAccount matched = null;
        for (UserAccount acc : accounts) {
            if (acc.getUsername().equalsIgnoreCase(username)) {
                matched = acc;
                break;
            }
        }
        if (matched == null) {
            return new AuthResult(null, "Username tidak ditemukan!");
        }
        if (!matched.getPassword().equals(password)) {
            return new AuthResult(null, "Password salah untuk akun '" + username + "'!");
        }
        if (!matched.getStatus().equalsIgnoreCase(status)) {
            return new AuthResult(null, "Status tidak sesuai! Akun terdaftar sebagai " + matched.getStatus() + ".");
        }
        return new AuthResult(matched, null);
    }

    public List<DishItem> getDishList() {
        return dishList;
    }

    public void addDish(String name, String category, String description, int price) {
        String id = "D" + String.format(Locale.US, "%02d", dishList.size() + 1);
        int img = getDefaultImageForCategory(category);
        dishList.add(0, new DishItem(id, name, category, description, price, true, img));
    }

    public int getDefaultImageForCategory(String category) {
        if ("Lauk Utama".equals(category)) return R.drawable.img_padang_rendang;
        if ("Sayur & Sambal".equals(category)) return R.drawable.img_padang_sayur;
        return R.drawable.img_padang_tehtalua;
    }

    public List<PromoItem> getPromoList() {
        return promoList;
    }

    public void addComboPromo(String title, int discountPercent, String dishId1, String dishId2, String validPeriod) {
        String id = "PR" + (promoList.size() + 1);
        promoList.add(0, new PromoItem(id, title, PromoItem.TYPE_COMBO, discountPercent,
                dishId1, dishId2, 0, validPeriod, true));
    }

    public void addMinSpendPromo(String title, int discountPercent, int minSpend, String validPeriod) {
        String id = "PR" + (promoList.size() + 1);
        promoList.add(0, new PromoItem(id, title, PromoItem.TYPE_MIN_SPEND, discountPercent,
                null, null, minSpend, validPeriod, true));
    }

    public PromoDiscountResult calculateBestDiscount() {
        if (cartList.isEmpty()) return new PromoDiscountResult(0, null);
        int subtotal = getCartSubtotal();
        int bestDiscount = 0;
        String bestTitle = null;

        for (PromoItem promo : promoList) {
            if (!promo.isActive()) continue;
            int candidate = 0;
            if (PromoItem.TYPE_COMBO.equals(promo.getType())) {
                CartItem c1 = findCartItemByDishId(promo.getDishId1());
                CartItem c2 = findCartItemByDishId(promo.getDishId2());
                if (c1 != null && c2 != null) {
                    if (promo.getDishId1().equals(promo.getDishId2())) {
                        if (c1.getQuantity() >= 2) {
                            candidate = (c1.getDishItem().getPrice() * 2 * promo.getDiscountPercent()) / 100;
                        }
                    } else {
                        int pairs = Math.min(c1.getQuantity(), c2.getQuantity());
                        int base = pairs * (c1.getDishItem().getPrice() + c2.getDishItem().getPrice());
                        candidate = (base * promo.getDiscountPercent()) / 100;
                    }
                }
            } else if (PromoItem.TYPE_MIN_SPEND.equals(promo.getType())) {
                if (subtotal >= promo.getMinSpend()) {
                    candidate = (subtotal * promo.getDiscountPercent()) / 100;
                }
            }
            if (candidate > bestDiscount) {
                bestDiscount = candidate;
                bestTitle = promo.getTitle();
            }
        }
        return new PromoDiscountResult(bestDiscount, bestTitle);
    }

    private CartItem findCartItemByDishId(String dishId) {
        if (dishId == null) return null;
        for (CartItem ci : cartList) {
            if (ci.getDishItem().getId().equals(dishId)) return ci;
        }
        return null;
    }

    public List<CartItem> getCartList() {
        return cartList;
    }

    public void addToCart(DishItem item) {
        for (CartItem ci : cartList) {
            if (ci.getDishItem().getId().equals(item.getId())) {
                ci.setQuantity(ci.getQuantity() + 1);
                return;
            }
        }
        cartList.add(new CartItem(item, 1));
    }

    public void updateCartQuantity(CartItem item, int delta) {
        int next = item.getQuantity() + delta;
        if (next <= 0) {
            cartList.remove(item);
        } else {
            item.setQuantity(next);
        }
    }

    public int getCartSubtotal() {
        int total = 0;
        for (CartItem ci : cartList) total += ci.getSubtotal();
        return total;
    }

    public int getCartTotalAfterDiscount() {
        return Math.max(0, getCartSubtotal() - calculateBestDiscount().discountAmount);
    }

    public int getCartItemCount() {
        int count = 0;
        for (CartItem ci : cartList) count += ci.getQuantity();
        return count;
    }

    public OrderRecord checkout(String customerUsername, String customerFullName, String serviceType) {
        if (cartList.isEmpty()) return null;
        StringBuilder summary = new StringBuilder();
        for (int i = 0; i < cartList.size(); i++) {
            CartItem ci = cartList.get(i);
            summary.append(ci.getQuantity()).append("x ").append(ci.getDishItem().getName());
            if (i < cartList.size() - 1) summary.append(", ");
        }
        PromoDiscountResult disc = calculateBestDiscount();
        int finalTotal = Math.max(0, getCartSubtotal() - disc.discountAmount);
        OrderRecord record = new OrderRecord(
                "NJ-" + (orderCounter++),
                customerUsername,
                customerFullName,
                serviceType,
                summary.toString(),
                disc.discountAmount,
                finalTotal,
                "Diproses"
        );
        orderHistory.add(0, record);
        cartList.clear();
        return record;
    }

    public List<OrderRecord> getOrderHistory() {
        return orderHistory;
    }

    public List<OrderRecord> getOrderHistoryForUser(String username, boolean isAdmin) {
        if (isAdmin) return new ArrayList<>(orderHistory);
        List<OrderRecord> filtered = new ArrayList<>();
        for (OrderRecord r : orderHistory) {
            if (r.getCustomerUsername() != null && r.getCustomerUsername().equalsIgnoreCase(username)) {
                filtered.add(r);
            }
        }
        return filtered;
    }

    public void clearCart() {
        cartList.clear();
    }

    public static String formatRupiah(int amount) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("in", "ID"));
        return "Rp " + nf.format(amount);
    }
}
