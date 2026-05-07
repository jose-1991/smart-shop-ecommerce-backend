package com.smartshop.config;

import com.smartshop.model.Category;
import com.smartshop.model.Product;
import com.smartshop.model.User;
import com.smartshop.model.enums.Role;
import com.smartshop.repository.CategoryRepository;
import com.smartshop.repository.ProductRepository;
import com.smartshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedCategories();
        seedProducts();
        seedUsers();
        log.info("✅ Datos de ejemplo cargados correctamente");
    }

    private void seedCategories() {
        if (categoryRepository.count() > 0) return;

        String[][] cats = {
            {"Televisores",        "Smart TVs 4K, OLED, QLED y más",            "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=400&q=80", "tv"},
            {"Refrigeradoras",     "Side-by-side, French Door, No Frost",        "https://images.unsplash.com/photo-1584568694244-14fbdf83bd30?w=400&q=80", "kitchen"},
            {"Lavadoras",          "Carga frontal y superior con inverter",       "https://images.unsplash.com/photo-1626806787461-102c1bfaaea1?w=400&q=80", "washer"},
            {"Microondas",         "Microondas con grill y horno de convección",  "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=400&q=80", "microwave"},
            {"Aire Acondicionado", "Split inverter y portátiles",                 "https://images.unsplash.com/photo-1585771724684-38269d6639fd?w=400&q=80", "ac"},
            {"Audio",              "Soundbars, parlantes y sistemas Hi-Fi",       "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&q=80", "audio"},
            {"Laptops",            "Laptops y computadoras de última generación", "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400&q=80", "laptop"},
            {"Smartphones",        "Teléfonos inteligentes Samsung y más",        "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400&q=80", "phone"}
        };
        for (String[] c : cats) {
            categoryRepository.save(Category.builder()
                    .name(c[0]).description(c[1]).imageUrl(c[2]).icon(c[3]).build());
        }
    }

    private void seedProducts() {
        if (productRepository.count() > 0) return;

        Category tv      = cat("Televisores");
        Category fridge  = cat("Refrigeradoras");
        Category washer  = cat("Lavadoras");
        Category micro   = cat("Microondas");
        Category ac      = cat("Aire Acondicionado");
        Category audio   = cat("Audio");
        Category laptop  = cat("Laptops");
        Category phone   = cat("Smartphones");

        // ── TELEVISORES ──────────────────────────────────────────────────────
        save("Samsung 65\" Neo QLED 4K QN65QN90C",
             "Pantalla Mini LED con Quantum Matrix Technology Pro. Procesador Neural Quantum 4K Gen2, " +
             "Dolby Atmos, HDR10+, 4 puertos HDMI 2.1 y 144 Hz para gaming. Smart TV Tizen.",
             1_799.99, 12,
             "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "QN65QN90CAFXZA", 4.8, 312, true, tv);

        save("LG 55\" OLED evo C3",
             "Panel OLED evo con procesador α9 Gen6 AI. Negro perfecto píxel por píxel, " +
             "Dolby Vision IQ, Dolby Atmos, 120 Hz, HDMI 2.1 y compatible con Apple AirPlay 2.",
             1_499.99, 8,
             "https://images.unsplash.com/photo-1593784991095-a205069470b6?w=600&h=600&fit=crop&auto=format&q=80",
             "LG", "OLED55C3PSA", 4.9, 287, true, tv);

        save("Samsung 50\" Crystal UHD 4K TU8000",
             "Procesador Crystal 4K, PurColor, HDR10+, Contrast Enhancer y Smart TV Tizen con Alexa integrado. " +
             "3 puertos HDMI, 2 USB.",
             549.99, 25,
             "https://images.unsplash.com/photo-1461151304267-38535e780c79?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "UN50TU8000FXZA", 4.5, 198, false, tv);

        save("LG 75\" NanoCell 4K NANO75",
             "Panel NanoCell de 75\" con Pure Colors mejorados, procesador Quad Core 4K, " +
             "Active HDR, ThinQ AI y Google Assistant integrado. Triple XR Reality.",
             899.99, 10,
             "https://images.unsplash.com/photo-1574375927938-d5a98e8ffe85?w=600&h=600&fit=crop&auto=format&q=80",
             "LG", "75NANO75UPA", 4.6, 145, false, tv);

        // ── REFRIGERADORAS ───────────────────────────────────────────────────
        save("Samsung 637L Side by Side RS27T5200SR",
             "Twin Cooling Plus mantiene la humedad ideal por separado en nevera y congelador. " +
             "Dispensador de agua y hielo, SpaceMax Technology y Panel Digital externo.",
             1_299.99, 10,
             "https://images.unsplash.com/photo-1584568694244-14fbdf83bd30?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "RS27T5200SR/AP", 4.7, 134, true, fridge);

        save("LG 587L French Door LRMVS3006S",
             "Door-in-Door para acceso rápido a tus favoritos. InstaView con panel iluminado, " +
             "Linear Compressor inverter, UVnano y Smart Diagnosis vía app ThinQ.",
             1_099.99, 14,
             "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=600&h=600&fit=crop&auto=format&q=80",
             "LG", "LRMVS3006S", 4.8, 176, true, fridge);

        save("Samsung 320L Top Mount RT32K5030S8",
             "No Frost total con compresor Digital Inverter de 10 años de garantía. " +
             "SpaceMax, Fresh Zone y Multi Flow para distribución uniforme del frío.",
             649.99, 20,
             "https://images.unsplash.com/photo-1571175443880-49e1d25b2bc5?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "RT32K5030S8/PE", 4.4, 89, false, fridge);

        // ── LAVADORAS ────────────────────────────────────────────────────────
        save("Samsung 22 kg Carga Frontal WW22CGC04KAH",
             "Motor Digital Inverter sin escobillas más silencioso y eficiente. " +
             "Burbuja Activa limpia en frío, IA Control para ciclos personalizados, 1400 RPM y pantalla digital.",
             799.99, 18,
             "https://images.unsplash.com/photo-1626806787461-102c1bfaaea1?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "WW22CGC04KAHPE", 4.8, 203, true, washer);

        save("LG 19 kg TurboWash F4WV910P2SE",
             "TurboWash 360° lava en solo 39 minutos. AI DD™ detecta el tipo de tela y ajusta " +
             "el ciclo automáticamente. Steam+ para higienización, 6 Motion y Wi-Fi integrado.",
             749.99, 15,
             "https://images.unsplash.com/photo-1567013127542-490d757e51fc?w=600&h=600&fit=crop&auto=format&q=80",
             "LG", "F4WV910P2SE", 4.7, 167, false, washer);

        save("Samsung 15 kg Carga Superior WA15CG5441BW",
             "Motor Digital Inverter eficiente, sistema Magic Dispenser para detergente, " +
             "Diamond Drum para cuidar las prendas y 700 RPM de centrifugado.",
             479.99, 22,
             "https://images.unsplash.com/photo-1582735689369-4fe89db7114c?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "WA15CG5441BWPE", 4.3, 112, false, washer);

        // ── MICROONDAS ───────────────────────────────────────────────────────
        save("Samsung 32L Microondas con Grill MC32K7055CT",
             "Horno microondas con grill y convección de 32 litros. Tecnología Triple Distribution " +
             "System, potencia 900W, 40 programas automáticos y panel táctil LED.",
             249.99, 30,
             "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "MC32K7055CT/EC", 4.5, 98, false, micro);

        save("LG NeoChef 25L MS2535GIS",
             "Magnetrón Smart Inverter para cocción uniforme y ahorro de energía 40%. " +
             "Sensor inteligente de humedad, descongelado automático y diseño EasyClean interior.",
             179.99, 35,
             "https://images.unsplash.com/photo-1585771724684-38269d6639fd?w=600&h=600&fit=crop&auto=format&q=80",
             "LG", "MS2535GIS", 4.4, 145, false, micro);

        // ── AIRE ACONDICIONADO ───────────────────────────────────────────────
        save("Samsung 18000 BTU WindFree AR18BXFAMWKXZX",
             "Tecnología WindFree™ distribuye el aire a través de 23 000 micro-orificios " +
             "sin corriente directa. Compresor Digital Inverter 8 Pole, Wi-Fi integrado, " +
             "modo Turbo y autolimpieza.",
             699.99, 20,
             "https://images.unsplash.com/photo-1585771724684-38269d6639fd?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "AR18BXFAMWKXZX", 4.7, 134, true, ac);

        save("LG 18000 BTU Dual Cool S4-W18KL3PA",
             "Compresor Dual Inverter más silencioso y eficiente con ahorro hasta 70%. " +
             "Filtro PM 1.0 para partículas ultrafinas, control vía app ThinQ, modo Auto y 4 velocidades.",
             799.99, 15,
             "https://images.unsplash.com/photo-1625961332771-3f40b0e2bdcf?w=600&h=600&fit=crop&auto=format&q=80",
             "LG", "S4-W18KL3PA", 4.6, 167, false, ac);

        // ── AUDIO ────────────────────────────────────────────────────────────
        save("Samsung Soundbar HW-Q990C 656W 11.1.4ch",
             "Sistema de barra de sonido de 11 canales y 1 subwoofer inalámbrico. " +
             "Dolby Atmos y DTS:X con SpaceFit Sound Pro. Compatible con Q-Symphony para TVs Samsung.",
             1_299.99, 12,
             "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "HW-Q990C/ZA", 4.8, 89, true, audio);

        save("LG Soundbar SP9YA 520W 5.1.2ch",
             "Barra de sonido con subwoofer inalámbrico y altavoces traseros. Meridian Audio, " +
             "Dolby Atmos, DTS:X, HDMI eARC y tecnología AI Sound Pro.",
             699.99, 18,
             "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=600&h=600&fit=crop&auto=format&q=80",
             "LG", "SP9YA", 4.6, 112, false, audio);

        // ── LAPTOPS ──────────────────────────────────────────────────────────
        save("Samsung Galaxy Book3 Pro 360 16\"",
             "Laptop 2 en 1 con pantalla AMOLED 3K 120Hz de 16\". Intel Core i7-1360P, " +
             "16GB LPDDR5, 512GB NVMe, S Pen incluido, lector de huellas y 63Wh de batería.",
             1_499.99, 8,
             "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "NP960QFG-KA1US", 4.8, 98, true, laptop);

        save("LG Gram 16\" 2-in-1 16T90R",
             "Solo 1.52 kg con pantalla IPS 2560×1600 táctil. Intel Core i7-1360P, 16GB, " +
             "512GB SSD, Thunderbolt 4, batería 80Wh que dura todo el día. Certificado MIL-STD-810H.",
             1_299.99, 10,
             "https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2?w=600&h=600&fit=crop&auto=format&q=80",
             "LG", "16T90R-K.AAB8U1", 4.7, 134, false, laptop);

        save("Apple MacBook Air M2 13\"",
             "Chip M2 con CPU 8 núcleos y GPU 10 núcleos. 8GB RAM unificada, 256GB SSD, " +
             "pantalla Liquid Retina 13.6\", cámara 1080p, lector MagSafe 2 y hasta 18h de batería.",
             1_099.99, 15,
             "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=600&h=600&fit=crop&auto=format&q=80",
             "Apple", "MLXW3LL/A", 4.9, 512, true, laptop);

        // ── SMARTPHONES ──────────────────────────────────────────────────────
        save("Samsung Galaxy S24 Ultra 256GB",
             "Pantalla Dynamic AMOLED 2X de 6.8\" QHD+ 120Hz. Snapdragon 8 Gen 3, " +
             "200MP + teleobjetivo 50MP 5x, S Pen integrado, carcasa de titanio y 5000 mAh.",
             1_299.99, 20,
             "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "SM-S928BZKPEUB", 4.9, 678, true, phone);

        save("Samsung Galaxy S24+ 256GB",
             "Pantalla Dynamic AMOLED 2X 6.7\" 120Hz. Snapdragon 8 Gen 3, triple cámara 50MP, " +
             "batería 4900 mAh con carga de 45W, Galaxy AI y chasis de armadura de titanio.",
             999.99, 22,
             "https://images.unsplash.com/photo-1610945264803-c22b62d2a7b3?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "SM-S926BZKPEUB", 4.8, 423, false, phone);

        save("Samsung Galaxy S24 128GB",
             "Pantalla Dynamic AMOLED 2X 6.2\" 120Hz. Snapdragon 8 Gen 3, triple cámara 50MP, " +
             "batería 4000 mAh, carga 25W, Galaxy AI y vidrio Corning Gorilla Glass Victus 2.",
             799.99, 30,
             "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=600&h=600&fit=crop&auto=format&q=80",
             "Samsung", "SM-S921BZKPEUB", 4.7, 534, true, phone);

        save("Apple iPhone 15 Pro 256GB",
             "Chip A17 Pro para rendimiento extraordinario. Diseño en titanio, cámara principal 48MP " +
             "con zoom óptico 3x, Dynamic Island, puerto USB-C con USB 3 y grabación ProRes 4K.",
             999.99, 18,
             "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=600&h=600&fit=crop&auto=format&q=80",
             "Apple", "MTUW3LL/A", 4.9, 892, true, phone);
    }

    private void save(String name, String desc, double price, int stock,
                      String img, String brand, String model,
                      double rating, int reviews, boolean featured, Category cat) {
        productRepository.save(Product.builder()
                .name(name).description(desc)
                .price(new BigDecimal(String.valueOf(price)))
                .stock(stock).imageUrl(img)
                .brand(brand).model(model)
                .rating(rating).reviewsCount(reviews)
                .featured(featured).category(cat)
                .createdAt(LocalDateTime.now())
                .build());
    }

    private Category cat(String name) {
        return categoryRepository.findByName(name).orElseThrow();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmail("admin@smartshop.com")) {
            userRepository.save(User.builder()
                    .name("Admin SmartShop").email("admin@smartshop.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN).createdAt(LocalDateTime.now()).build());
        }
        if (!userRepository.existsByEmail("user@smartshop.com")) {
            userRepository.save(User.builder()
                    .name("Usuario Demo").email("user@smartshop.com")
                    .password(passwordEncoder.encode("user123"))
                    .role(Role.USER).createdAt(LocalDateTime.now()).build());
        }
    }
}
