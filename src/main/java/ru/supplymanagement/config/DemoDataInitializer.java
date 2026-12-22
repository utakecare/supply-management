package ru.supplymanagement.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.supplymanagement.entity.Product;
import ru.supplymanagement.entity.ProductCategory;
import ru.supplymanagement.entity.Supplier;
import ru.supplymanagement.entity.SupplierPrice;
import ru.supplymanagement.dto.request.DeliveryCreateRequest;
import ru.supplymanagement.dto.request.DeliveryCreateRequest.DeliveryItemRequest;
import ru.supplymanagement.repository.ProductRepository;
import ru.supplymanagement.repository.SupplierPriceRepository;
import ru.supplymanagement.repository.SupplierRepository;
import ru.supplymanagement.service.DeliveryService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Наполняет пустую базу демонстрационными данными:
 * 3 поставщика, 4 вида продукции (2 вида яблок и 2 вида груш), цены на текущий период
 * и несколько поставок, в том числе многострочных.
 *
 * Период действия цен и даты поставок рассчитываются от текущей даты, поэтому
 * приложение остаётся работоспособным в любой день запуска.
 */
@Component
@ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true", matchIfMissing = true)
public class DemoDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final SupplierPriceRepository supplierPriceRepository;
    private final DeliveryService deliveryService;

    public DemoDataInitializer(
            SupplierRepository supplierRepository,
            ProductRepository productRepository,
            SupplierPriceRepository supplierPriceRepository,
            DeliveryService deliveryService
    ) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.supplierPriceRepository = supplierPriceRepository;
        this.deliveryService = deliveryService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (supplierRepository.count() > 0) {
            return;
        }

        Supplier sadyKubani = supplierRepository.save(new Supplier("ООО «Сады Кубани»"));
        Supplier sadyCrimea = supplierRepository.save(new Supplier("ООО «Сады Крыма»"));
        Supplier sadyKavkaza = supplierRepository.save(new Supplier("ООО «Сады Кавказа»"));

        Product appleGolden = productRepository.save(new Product("Яблоки Голден", ProductCategory.APPLE));
        Product appleGrannySmith = productRepository.save(new Product("Яблоки Гренни Смит", ProductCategory.APPLE));
        Product pearVkysnaya = productRepository.save(new Product("Груша Вкусная", ProductCategory.PEAR));
        Product pearSladkaya = productRepository.save(new Product("Груша Сладкая", ProductCategory.PEAR));

        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(today);
        LocalDate priceFrom = currentMonth.minusMonths(1).atDay(1);
        LocalDate priceTo = currentMonth.atEndOfMonth();


        BigDecimal[][] prices = {
                {new BigDecimal("120.00"), new BigDecimal("135.00"), new BigDecimal("190.00"), new BigDecimal("175.00")},
                {new BigDecimal("115.00"), new BigDecimal("128.00"), new BigDecimal("185.00"), new BigDecimal("170.00")},
                {new BigDecimal("125.00"), new BigDecimal("140.00"), new BigDecimal("195.00"), new BigDecimal("180.00")}
        };

        Supplier[] suppliers = {sadyKubani, sadyCrimea, sadyKavkaza};
        Product[] products = {appleGolden, appleGrannySmith, pearVkysnaya, pearSladkaya};
        for (int supplierIndex = 0; supplierIndex < suppliers.length; supplierIndex++) {
            for (int productIndex = 0; productIndex < products.length; productIndex++) {
                supplierPriceRepository.save(new SupplierPrice(
                        suppliers[supplierIndex],
                        products[productIndex],
                        prices[supplierIndex][productIndex],
                        priceFrom,
                        priceTo));
            }
        }


        deliveryService.accept(new DeliveryCreateRequest(
                sadyKubani.getId(),
                today.minusDays(18),
                List.of(
                        new DeliveryItemRequest(appleGolden.getId(), new BigDecimal("240.500")),
                        new DeliveryItemRequest(appleGrannySmith.getId(), new BigDecimal("180.000")),
                        new DeliveryItemRequest(pearVkysnaya.getId(), new BigDecimal("120.250")))));
        deliveryService.accept(new DeliveryCreateRequest(
                sadyCrimea.getId(),
                today.minusDays(11),
                List.of(
                        new DeliveryItemRequest(appleGolden.getId(), new BigDecimal("310.000")),
                        new DeliveryItemRequest(pearSladkaya.getId(), new BigDecimal("150.500")))));
        deliveryService.accept(new DeliveryCreateRequest(
                sadyKavkaza.getId(),
                today.minusDays(6),
                List.of(
                        new DeliveryItemRequest(appleGrannySmith.getId(), new BigDecimal("200.250")),
                        new DeliveryItemRequest(pearVkysnaya.getId(), new BigDecimal("95.750")),
                        new DeliveryItemRequest(pearSladkaya.getId(), new BigDecimal("130.000")))));
        deliveryService.accept(new DeliveryCreateRequest(
                sadyKubani.getId(),
                today.minusDays(2),
                List.of(new DeliveryItemRequest(pearVkysnaya.getId(), new BigDecimal("160.000")))));
        deliveryService.accept(new DeliveryCreateRequest(
                sadyCrimea.getId(),
                today,
                List.of(
                        new DeliveryItemRequest(appleGrannySmith.getId(), new BigDecimal("140.750")),
                        new DeliveryItemRequest(pearVkysnaya.getId(), new BigDecimal("85.500")))));

        log.info(
                "Созданы демо-данные: {} поставщика, {} видов продукции, цены на период {} — {}, {} поставок.",
                suppliers.length,
                products.length,
                priceFrom,
                priceTo,
                deliveryService.list(priceFrom, priceTo, null).size());
    }
}
