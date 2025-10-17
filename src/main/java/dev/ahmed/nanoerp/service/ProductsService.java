    package dev.ahmed.nanoerp.service;

    import java.util.List;
    import org.springframework.stereotype.Service;
    import dev.ahmed.nanoerp.repository.ProductsRepository;
    import dev.ahmed.nanoerp.repository.StoreRepository;
    import jakarta.transaction.Transactional;
    import dev.ahmed.nanoerp.dto.ProductRequest;
    import dev.ahmed.nanoerp.dto.ProductResponse;
    import dev.ahmed.nanoerp.exception.DomainException;
    import dev.ahmed.nanoerp.mapper.ProductMapper;
import dev.ahmed.nanoerp.model.Product;
import dev.ahmed.nanoerp.model.ProductImage;
import dev.ahmed.nanoerp.model.Store;

    @Service
    public class ProductsService {
        private StoreRepository storeRepository;
        private ProductsRepository productsRepository;
        private StoreService storeService;

        public ProductsService(StoreService storeService ,StoreRepository storeRepository, ProductsRepository productsRepository){
            this.storeRepository = storeRepository;
            this.productsRepository = productsRepository;
            this.storeService=storeService;
        }
        
        

    @Transactional
    public List<ProductResponse> getAllProducts(Long storeId){
        return productsRepository.findAllProductsWithImgsByStoreIdOrderByCreatedAtDesc(storeId)
                .stream()
                .map(ProductMapper::toResponse).toList();
    }

    public ProductResponse getProduct(Long productId){
        return productsRepository.findById(productId)
                .map(ProductMapper::toResponse)
                .orElseThrow(() -> DomainException.notFound("Not Found"));
    }


    public ProductResponse createProduct(ProductRequest request, long storeId){
        Product product = new Product();
        Store store = storeRepository.findById(storeId).orElseThrow(
            () -> DomainException.notFound("Not Found")
        );

        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setSlug(request.getSlug());
        product.setDescription(request.getDescription());
        product.setShortDescription(request.getShortDescription());
        product.setPrice(request.getPrice());
        product.setCost(request.getCost());
        product.setCategory(request.getCategory());
        product.setStatus(request.getStatus());
        product.setWeight(request.getWeight());
        product.setLength(request.getLength());
        product.setWidth(request.getWidth());
        product.setHeight(request.getHeight());
        product.setStockQuantity(request.getStockQuantity());
        product.setDescription(request.getDescription());
        product.setImages(
            request.getImages().stream().map(
                imgDto -> {
                    ProductImage img = new ProductImage();
                    if (imgDto.getImageIndex() >= 6) {
                        throw DomainException.forbidden("Forbidden");
                    }
                    img.setImageIndex(imgDto.getImageIndex());
                    img.setPrimaryImage(imgDto.isPrimaryImage());
                    img.setFilename(imgDto.getFilename());
                    img.setSizeBytes(imgDto.getSizeBytes());
                    img.setData(imgDto.getData());
                    img.setProduct(product);

                    return img;
                }
            ).toList()
        );
        product.setStore(store);

        if (!storeService.getCurrentUser().equals(store.getOwner())) {
            throw DomainException.unauthorized("unAuthraized");
        }

        productsRepository.save(product);

        return ProductMapper.toResponse(product);

    }


    @Transactional
    public ProductResponse editProduct(long storeId,long productId, ProductRequest request){
        Product product = productsRepository.findByIdAndStoreIdAndOwnerId(
            productId, storeId, storeService.getCurrentUser().getId()
        ).orElseThrow(() -> DomainException.forbidden("Product not found or access denied"));

            if (request.getSku() != null) product.setSku(request.getSku());
            if (request.getName() != null) product.setName(request.getName());
            if (request.getSlug() != null) product.setSlug(request.getSlug());
            if (request.getDescription() != null) product.setDescription(request.getDescription());
            if (request.getShortDescription() != null) product.setShortDescription(request.getShortDescription());
            if (request.getPrice() != null) product.setPrice(request.getPrice());
            if (request.getCost() != null) product.setCost(request.getCost());
            if (request.getCategory() != null) product.setCategory(request.getCategory());
            if (request.getStatus() != null) product.setStatus(request.getStatus());
            if (request.getWeight() != null) product.setWeight(request.getWeight());
            if (request.getLength() != null) product.setLength(request.getLength());
            if (request.getWidth() != null) product.setWidth(request.getWidth());
            if (request.getHeight() != null) product.setHeight(request.getHeight());
            if (request.getStockQuantity() != null) product.setStockQuantity(request.getStockQuantity());
            long images_count = product.getImages().stream().count();

            if (request.getImages() != null) {
                    if (images_count >= 6) {
                    throw DomainException.forbidden("forbidden");
                }

                var newImages = request.getImages().stream().map(
                    newimgs->{
                        ProductImage image = new ProductImage();

                        image.setFilename(newimgs.getFilename());
                        image.setImageIndex(newimgs.getImageIndex());
                        image.setPrimaryImage(newimgs.isPrimaryImage());
                        image.setData(newimgs.getData());
                        image.setSizeBytes(newimgs.getSizeBytes());
                        image.setProduct(product);
                        return image;
                    }
                ).toList();
                
                product.setImages(newImages);
                
            }
                productsRepository.save(product);

                return ProductMapper.toResponse(product);

    }

    @Transactional
    public void deleteproduct(Long storeId, long porductId){
        
        Product product = productsRepository.findByIdAndStoreIdAndOwnerId(
            porductId, storeId, storeService.getCurrentUser().getId()
        ).orElseThrow(() -> DomainException.unauthorized("Product not found or access denied"));

        productsRepository.delete(product);

    }








    }


