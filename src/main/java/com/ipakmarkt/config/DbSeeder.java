package com.ipakmarkt.config;

import com.ipakmarkt.entity.*;
import com.ipakmarkt.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DbSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final PasswordEncoder passwordEncoder;

    public DbSeeder(UserRepository userRepository, CategoryRepository categoryRepository,
                    ProductRepository productRepository, ProductImageRepository productImageRepository,
                    PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Seed Admin User
        if (!userRepository.existsByEmail("admin@ipakmarkt.uz")) {
            User admin = User.builder()
                    .email("admin@ipakmarkt.uz")
                    .fullName("Tizim Admini")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .role(UserRole.ADMIN)
                    .isEmailVerified(true)
                    .build();
            userRepository.save(admin);
        }

        // Seed categories + products
        if (categoryRepository.count() == 0) {
            seedElectronics();
            seedClothes();
            seedHome();
            seedSports();
            seedBeauty();
        }
    }

    private void seedElectronics() {
        Category cat = categoryRepository.save(Category.builder()
                .nameUz("Elektronika").nameRu("Электроника").slug("elektronika")
                .icon3dUrl("💻").displayOrder(1).isActive(true).build());

        String[][] products = {
            {"Samsung Galaxy S24", "350000", "380000", "10", "samsung-galaxy-s24",
             "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=600",
             "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=600",
             "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=600"},
            {"iPhone 15 Pro", "1250000", "1350000", "5", "iphone-15-pro",
             "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=600",
             "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=600",
             "https://images.unsplash.com/photo-1565849904461-04a58ad377e0?w=600"},
            {"MacBook Air M3", "1450000", "1550000", "8", "macbook-air-m3",
             "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=600",
             "https://images.unsplash.com/photo-1611186871525-3f2e6b32d0f1?w=600",
             "https://images.unsplash.com/photo-1541807084-5c52b6b3adef?w=600"},
            {"Sony WH-1000XM5 Quloqchin", "420000", "480000", "15", "sony-wh1000xm5",
             "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600",
             "https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=600",
             "https://images.unsplash.com/photo-1583394838336-acd977736f90?w=600"},
            {"Samsung 55\" QLED TV", "1800000", "2100000", "3", "samsung-55-qled",
             "https://images.unsplash.com/photo-1593784991095-a205069470b6?w=600",
             "https://images.unsplash.com/photo-1571415060716-baff5f717f6a?w=600",
             "https://images.unsplash.com/photo-1461151304267-38535e780c79?w=600"},
            {"Apple iPad Air", "780000", "850000", "12", "apple-ipad-air",
             "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=600",
             "https://images.unsplash.com/photo-1561154464-82e9adf32764?w=600",
             "https://images.unsplash.com/photo-1589739900243-4b52cd9b104e?w=600"},
            {"Canon EOS R50 Kamera", "950000", "1100000", "6", "canon-eos-r50",
             "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=600",
             "https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=600",
             "https://images.unsplash.com/photo-1551969014-7d2c4cddf0b6?w=600"},
            {"Xiaomi Mi Smart Speaker", "85000", "100000", "25", "xiaomi-smart-speaker",
             "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=600",
             "https://images.unsplash.com/photo-1589003077984-894e133dabab?w=600",
             "https://images.unsplash.com/photo-1525869916826-972b7b2d2a9f?w=600"},
            {"Dell XPS 15 Laptop", "1650000", "1800000", "4", "dell-xps-15",
             "https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?w=600",
             "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=600",
             "https://images.unsplash.com/photo-1484788984921-03950022c9ef?w=600"},
            {"PlayStation 5", "1200000", "1400000", "7", "playstation-5",
             "https://images.unsplash.com/photo-1607853202273-797f1c22a38e?w=600",
             "https://images.unsplash.com/photo-1605134513573-384dcf99a44c?w=600",
             "https://images.unsplash.com/photo-1617625802912-cde586faf749?w=600"}
        };
        seedProducts(cat, products);
    }

    private void seedClothes() {
        Category cat = categoryRepository.save(Category.builder()
                .nameUz("Kiyim-kechak").nameRu("Одежда").slug("kiyim")
                .icon3dUrl("👗").displayOrder(2).isActive(true).build());

        String[][] products = {
            {"Erkaklar ko'ylagi (Slim Fit)", "85000", "110000", "50", "erkaklar-koylagasi",
             "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?w=600",
             "https://images.unsplash.com/photo-1621072156002-e2fccdc0b176?w=600",
             "https://images.unsplash.com/photo-1596755389378-c31d21fd1273?w=600"},
            {"Ayollar ko'ylagi", "95000", "130000", "40", "ayollar-koylagasi",
             "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?w=600",
             "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=600",
             "https://images.unsplash.com/photo-1552902865-b72c031ac5ea?w=600"},
            {"Nike Running Poyabzali", "380000", "450000", "30", "nike-running",
             "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600",
             "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?w=600",
             "https://images.unsplash.com/photo-1491553895911-0055eca6402d?w=600"},
            {"Adidas Treniki", "180000", "220000", "45", "adidas-treniki",
             "https://images.unsplash.com/photo-1562183241-b937e9102e7d?w=600",
             "https://images.unsplash.com/photo-1598300042247-d088f8ab3a91?w=600",
             "https://images.unsplash.com/photo-1556906781-9a412961a28b?w=600"},
            {"Kuz Kurtka", "320000", "420000", "20", "kuz-kurtka",
             "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=600",
             "https://images.unsplash.com/photo-1548126032-079a0fb0099d?w=600",
             "https://images.unsplash.com/photo-1512327428889-c3f3b0b33dcc?w=600"},
            {"Denim Shim", "160000", "200000", "60", "denim-shim",
             "https://images.unsplash.com/photo-1542272604-787c3835535d?w=600",
             "https://images.unsplash.com/photo-1604176354204-9268737828e4?w=600",
             "https://images.unsplash.com/photo-1555689502-c4b22d76c56f?w=600"},
            {"Polo Futbolka", "65000", "90000", "80", "polo-futbolka",
             "https://images.unsplash.com/photo-1586363104862-3a5e2ab60d99?w=600",
             "https://images.unsplash.com/photo-1618354691373-d851c5c3a990?w=600",
             "https://images.unsplash.com/photo-1576566588028-4147f3842f27?w=600"},
            {"Qishki Sharf va Qo'lqop", "75000", "95000", "35", "qishki-sharf",
             "https://images.unsplash.com/photo-1520903920243-00d872a2d1c9?w=600",
             "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=600",
             "https://images.unsplash.com/photo-1461354464878-ad92f492a5a0?w=600"},
            {"Sport Poyabzali", "280000", "350000", "25", "sport-poyabzali",
             "https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=600",
             "https://images.unsplash.com/photo-1605408499391-6368c628ef42?w=600",
             "https://images.unsplash.com/photo-1600185365483-26d7a4cc7519?w=600"},
            {"Erkaklar kostyumi", "650000", "800000", "15", "erkaklar-kostyumi",
             "https://images.unsplash.com/photo-1507679799987-c73779587ccf?w=600",
             "https://images.unsplash.com/photo-1593030761757-71fae45fa0e7?w=600",
             "https://images.unsplash.com/photo-1622470953794-aa9c70b0fb9d?w=600"}
        };
        seedProducts(cat, products);
    }

    private void seedHome() {
        Category cat = categoryRepository.save(Category.builder()
                .nameUz("Uy va bog'").nameRu("Дом и сад").slug("uy-va-bog")
                .icon3dUrl("🏠").displayOrder(3).isActive(true).build());

        String[][] products = {
            {"Dyson V15 Changyutgich", "1200000", "1400000", "8", "dyson-v15",
             "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=600",
             "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=600",
             "https://images.unsplash.com/photo-1584568694244-14fbdf83bd30?w=600"},
            {"Koffemashina DeLonghi", "380000", "450000", "12", "delonghi-koffemashina",
             "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=600",
             "https://images.unsplash.com/photo-1510972527921-ce03766a1cf1?w=600",
             "https://images.unsplash.com/photo-1442975631134-fffcd67b8f14?w=600"},
            {"Mikrotolqinli Pech Samsung", "250000", "320000", "20", "samsung-pech",
             "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=600",
             "https://images.unsplash.com/photo-1556909172-54557c7e4fb7?w=600",
             "https://images.unsplash.com/photo-1584568694244-14fbdf83bd30?w=600"},
            {"Yotoq xonasi to'shagi", "850000", "1100000", "5", "yotoq-toshagi",
             "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600",
             "https://images.unsplash.com/photo-1538688525198-9b88f6f53126?w=600",
             "https://images.unsplash.com/photo-1567538096630-e0c55bd6374c?w=600"},
            {"Bosh aralashtirgich Bosch", "180000", "230000", "18", "bosch-mixer",
             "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=600",
             "https://images.unsplash.com/photo-1585515320310-259814833e62?w=600",
             "https://images.unsplash.com/photo-1591261730799-ee4e6c2d16d7?w=600"},
            {"Gaz plitkasi 4 ochoqli", "420000", "550000", "10", "gaz-plitka",
             "https://images.unsplash.com/photo-1556909172-54557c7e4fb7?w=600",
             "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=600",
             "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=600"},
            {"Kir yuvish mashina Samsung", "1350000", "1600000", "6", "samsung-washing",
             "https://images.unsplash.com/photo-1626806787461-102c1bfaaea1?w=600",
             "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=600",
             "https://images.unsplash.com/photo-1584568694244-14fbdf83bd30?w=600"},
            {"Lampa Philips Smart", "95000", "120000", "40", "philips-smart-lampa",
             "https://images.unsplash.com/photo-1513506003901-1e6a35bbe9c1?w=600",
             "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=600",
             "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"},
            {"Muzlatgich LG", "1750000", "2100000", "4", "lg-muzlatgich",
             "https://images.unsplash.com/photo-1571175443880-49e1d25b2bc5?w=600",
             "https://images.unsplash.com/photo-1584568694244-14fbdf83bd30?w=600",
             "https://images.unsplash.com/photo-1626806787461-102c1bfaaea1?w=600"},
            {"Pol pardasi 3x4m", "380000", "480000", "15", "pol-pardasi",
             "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600",
             "https://images.unsplash.com/photo-1484101403633-562f891dc89a?w=600",
             "https://images.unsplash.com/photo-1567538096630-e0c55bd6374c?w=600"}
        };
        seedProducts(cat, products);
    }

    private void seedSports() {
        Category cat = categoryRepository.save(Category.builder()
                .nameUz("Sport va fitnes").nameRu("Спорт и фитнес").slug("sport")
                .icon3dUrl("⚽").displayOrder(4).isActive(true).build());

        String[][] products = {
            {"Futbol to'pi Adidas", "65000", "85000", "30", "futbol-topi",
             "https://images.unsplash.com/photo-1575361204480-aadea25e6e68?w=600",
             "https://images.unsplash.com/photo-1565799080480-f8c3e4e34e73?w=600",
             "https://images.unsplash.com/photo-1522778119026-d647f0596c20?w=600"},
            {"Yoga matsa", "85000", "100000", "50", "yoga-matsa",
             "https://images.unsplash.com/photo-1601925228099-3bb19e426c32?w=600",
             "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?w=600",
             "https://images.unsplash.com/photo-1575052814086-f385e2e2ad1b?w=600"},
            {"Velosiped Trek FX3", "1850000", "2200000", "5", "trek-velosiped",
             "https://images.unsplash.com/photo-1485965120184-e220f721d03e?w=600",
             "https://images.unsplash.com/photo-1507035895480-2b3156c31fc8?w=600",
             "https://images.unsplash.com/photo-1532298229144-0ec0c57515c7?w=600"},
            {"Boks qo'lqoplari", "120000", "160000", "20", "boks-qolqop",
             "https://images.unsplash.com/photo-1605296867304-46d5465a13f1?w=600",
             "https://images.unsplash.com/photo-1547153760-18fc86324498?w=600",
             "https://images.unsplash.com/photo-1549719386-74dfcbf7dbed?w=600"},
            {"Suzish ko'zoynak", "45000", "60000", "40", "suzish-kozoynak",
             "https://images.unsplash.com/photo-1530549387789-4c1017266635?w=600",
             "https://images.unsplash.com/photo-1571902943202-507ec2618e8f?w=600",
             "https://images.unsplash.com/photo-1560090995-02fef49e0c86?w=600"},
            {"Besmen 150kg", "180000", "220000", "15", "besmen-150kg",
             "https://images.unsplash.com/photo-1574680096145-d05b474e2155?w=600",
             "https://images.unsplash.com/photo-1517963879433-6ad2b056d712?w=600",
             "https://images.unsplash.com/photo-1581009137042-c552e485697a?w=600"},
            {"Skipping arqon", "35000", "50000", "60", "skipping-arqon",
             "https://images.unsplash.com/photo-1594737626072-90dc274bc2bd?w=600",
             "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?w=600",
             "https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=600"},
            {"Tennis raketkasi", "280000", "350000", "12", "tennis-raketka",
             "https://images.unsplash.com/photo-1545809074-59472b3f5ecc?w=600",
             "https://images.unsplash.com/photo-1612872087720-bb876e2e67d1?w=600",
             "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=600"},
            {"Fitness tracker Garmin", "420000", "520000", "18", "garmin-tracker",
             "https://images.unsplash.com/photo-1575311373937-040b8e1fd5b6?w=600",
             "https://images.unsplash.com/photo-1552693673-1bf958298935?w=600",
             "https://images.unsplash.com/photo-1544966503-7cc78d900fc9?w=600"},
            {"Dumbell to'plami 10kg", "350000", "420000", "10", "dumbell-toplami",
             "https://images.unsplash.com/photo-1517963879433-6ad2b056d712?w=600",
             "https://images.unsplash.com/photo-1534438327276-14e5300c3a48?w=600",
             "https://images.unsplash.com/photo-1581009137042-c552e485697a?w=600"}
        };
        seedProducts(cat, products);
    }

    private void seedBeauty() {
        Category cat = categoryRepository.save(Category.builder()
                .nameUz("Go'zallik va sog'liq").nameRu("Красота и здоровье").slug("gozallik")
                .icon3dUrl("💄").displayOrder(5).isActive(true).build());

        String[][] products = {
            {"Parfyum Chanel No.5", "650000", "780000", "10", "chanel-no5",
             "https://images.unsplash.com/photo-1541643600914-78b084683702?w=600",
             "https://images.unsplash.com/photo-1588776814546-1ffbb3f9c6a0?w=600",
             "https://images.unsplash.com/photo-1592945403244-b3fbafd7f539?w=600"},
            {"Tonal krem Maybelline", "85000", "110000", "40", "maybelline-tonal",
             "https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=600",
             "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=600",
             "https://images.unsplash.com/photo-1595348020949-87cdfbb44174?w=600"},
            {"Shampun Loreal", "55000", "75000", "60", "loreal-shampun",
             "https://images.unsplash.com/photo-1608248543803-ba4f8c70ae0b?w=600",
             "https://images.unsplash.com/photo-1631390737568-c1c2a4c9bb41?w=600",
             "https://images.unsplash.com/photo-1556228578-8c89e6adf883?w=600"},
            {"Yuz kremi Nivea", "45000", "60000", "80", "nivea-yuz-kremi",
             "https://images.unsplash.com/photo-1556228578-8c89e6adf883?w=600",
             "https://images.unsplash.com/photo-1601612628452-9e99ced43524?w=600",
             "https://images.unsplash.com/photo-1556760544-74068565f05c?w=600"},
            {"Elektr tish cho'tkasi", "180000", "230000", "25", "elektr-tish-chotkasi",
             "https://images.unsplash.com/photo-1559591937-5e4f6f3fba62?w=600",
             "https://images.unsplash.com/photo-1618375569909-3c8616cf7733?w=600",
             "https://images.unsplash.com/photo-1607619056574-7b8d3ee536b2?w=600"},
            {"Soch fe'ni Dyson", "380000", "480000", "12", "dyson-soch-feni",
             "https://images.unsplash.com/photo-1522338242992-e1a54906a8da?w=600",
             "https://images.unsplash.com/photo-1560472354-b33ff0c44a43?w=600",
             "https://images.unsplash.com/photo-1500840216050-6ffa99d75160?w=600"},
            {"Quruq gigienik deodorant", "35000", "50000", "100", "quruq-deodorant",
             "https://images.unsplash.com/photo-1556228578-8c89e6adf883?w=600",
             "https://images.unsplash.com/photo-1556760544-74068565f05c?w=600",
             "https://images.unsplash.com/photo-1601601392453-56d5c4d9b42e?w=600"},
            {"Qon bosimi o'lchagich", "250000", "320000", "20", "qon-bosimi-olchagich",
             "https://images.unsplash.com/photo-1559757148-5c350d0d3c56?w=600",
             "https://images.unsplash.com/photo-1576091160550-2173dba999ef?w=600",
             "https://images.unsplash.com/photo-1530026405186-ed1f139313f8?w=600"},
            {"Vitaminder kompleks", "120000", "160000", "35", "vitaminder-kompleks",
             "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=600",
             "https://images.unsplash.com/photo-1607619056574-7b8d3ee536b2?w=600",
             "https://images.unsplash.com/photo-1559757175-0eb30cd8c063?w=600"},
            {"Gel pardoz vositalari to'plami", "95000", "130000", "45", "gel-pardoz-toplami",
             "https://images.unsplash.com/photo-1607619056574-7b8d3ee536b2?w=600",
             "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=600",
             "https://images.unsplash.com/photo-1600334089648-b0d9d3028eb2?w=600"}
        };
        seedProducts(cat, products);
    }

    private void seedProducts(Category cat, String[][] productsData) {
        for (String[] p : productsData) {
            try {
                String name = p[0];
                BigDecimal price = new BigDecimal(p[1]);
                BigDecimal oldPrice = new BigDecimal(p[2]);
                int stock = Integer.parseInt(p[3]);
                String slug = p[4];
                int discount = (int) Math.round((1 - price.doubleValue() / oldPrice.doubleValue()) * 100);

                Product product = productRepository.save(Product.builder()
                        .category(cat)
                        .sku("SKU-" + slug.toUpperCase().replace("-", "") + "-" + System.nanoTime() % 10000)
                        .name(name)
                        .slug(slug + "-" + System.nanoTime() % 100000)
                        .description(name + " — sifatli va ishonchli mahsulot. IpakMarkt do'konida eng yaxshi narxda!")
                        .price(price)
                        .oldPrice(oldPrice)
                        .discountPercent(discount)
                        .stockQuantity(stock)
                        .ratingAvg(new BigDecimal("4.5"))
                        .reviewsCount(0)
                        .isNew(true)
                        .isActive(true)
                        .build());

                // Save 3 images
                for (int i = 5; i < Math.min(p.length, 8); i++) {
                    productImageRepository.save(ProductImage.builder()
                            .product(product)
                            .imageUrl(p[i])
                            .isMain(i == 5)
                            .displayOrder(i - 5)
                            .build());
                }
            } catch (Exception e) {
                System.err.println("Seed error for product: " + p[0] + " - " + e.getMessage());
            }
        }
    }
}
