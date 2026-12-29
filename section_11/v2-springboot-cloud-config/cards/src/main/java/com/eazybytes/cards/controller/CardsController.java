package com.eazybytes.cards.controller;


import com.eazybytes.cards.constants.CardsConstants;
import com.eazybytes.cards.dto.CardsContactInfoDTO;
import com.eazybytes.cards.dto.CardsDTO;
import com.eazybytes.cards.dto.ErrorResponseDTO;
import com.eazybytes.cards.dto.ResponseDTO;
import com.eazybytes.cards.service.ICardsService;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "CRUD REST APIs for Cards in EazyBank",
        description = "CRUD REST APIs in EazyBank to CREATE, UPDATE, FETCH AND DELETE card details"
)
@RestController
@RequestMapping(path = "/api", produces = {MediaType.APPLICATION_JSON_VALUE})
//@AllArgsConstructor
@Validated
public class CardsController {

    private static final Logger logger = LoggerFactory.getLogger(CardsController.class);
    private final ICardsService cardsService;
    private CardsContactInfoDTO cardsContactInfoDTO;
    private Environment environment;


    public CardsController(ICardsService cardsService, CardsContactInfoDTO cardsContactInfoDTO,
                           Environment environment){
        this.cardsService = cardsService;
        this.cardsContactInfoDTO = cardsContactInfoDTO;
        this.environment = environment;
    }

    @Value("${build.version}")
    private String buildInfo;


    @Operation(
            summary = "Create Card REST API",
            description = "REST API to create new Card inside EazyBank"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "HTTP Status CREATED"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error"
            )
    }
    )
    @PostMapping("/create")
    public ResponseEntity<ResponseDTO> createCard(@RequestParam
                                                  @Pattern(regexp = "^$|[0-9]{10}", message = "Mobile number must be a 10-digit number")
                                                  String mobileNumber){
        logger.info("Creating cards for mobileNumber:{}",mobileNumber);
        cardsService.createCard(mobileNumber);
        logger.info("Successfully created card for mobileNumber: {}", mobileNumber);
        return ResponseEntity.status(HttpStatus.CREATED).
                body(new ResponseDTO(CardsConstants.STATUS_201,CardsConstants.MESSAGE_201));

    }

    @Operation(
            summary = "Fetch Card Details REST API",
            description = "REST API to fetch card details based on a mobile number"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            )
    })
    @GetMapping("/fetch")
    public ResponseEntity<CardsDTO> fetchCardDetails(
            @RequestHeader("eazybank-correlation-id") String correlationId,
            @RequestParam  @Pattern(regexp = "^$|[0-9]{10}", message = "Mobile number must be a 10-digit number")
                                                     String mobileNumber){
        logger.info("Fetching card details for mobileNumber: {}", mobileNumber);
        CardsDTO cardsDTO = cardsService.fetchCard(mobileNumber);
        logger.info("Successfully fetched card details for mobileNumber: {}", mobileNumber);
        return ResponseEntity.status(HttpStatus.OK)
                .body(cardsDTO);
    }

    @Operation(
            summary = "Update Card Details REST API",
            description = "REST API to update card details based on a card number"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            )
    })
    @PutMapping("/update")
    public ResponseEntity<ResponseDTO> updateCardDetails(@Valid  @RequestBody CardsDTO cardsDTO){
        logger.info("Updating card details for cardNumber: {}", cardsDTO.getCardNumber());
        Boolean isUpdated = cardsService.updateCardDetails(cardsDTO);

        if (isUpdated){
            logger.info("Successfully updated card details for cardNumber: {}", cardsDTO.getCardNumber());
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseDTO(CardsConstants.STATUS_200,CardsConstants.MESSAGE_200));

        }
        else{
            logger.warn("Failed to update card details for cardNumber: {}", cardsDTO.getCardNumber());
            return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED)
                    .body(new ResponseDTO(CardsConstants.STATUS_417 , CardsConstants.MESSAGE_417_UPDATE));

        }
    }

    @Operation(
            summary = "Delete Card Details REST API",
            description = "REST API to delete Card details based on a mobile number"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            )
    })
    @DeleteMapping("/delete")
    public ResponseEntity<ResponseDTO> deleteCardDetails(@RequestParam

                                                         String mobileNumber){
        logger.info("Deleting card details for mobileNumber: {}", mobileNumber);
        Boolean isDeleted = cardsService.deleteCardDetails(mobileNumber);
        if (isDeleted){
            logger.info("Successfully deleted card details for mobileNumber: {}", mobileNumber);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseDTO(CardsConstants.STATUS_200,CardsConstants.MESSAGE_200));

        }
        else{
            logger.warn("Failed to delete card details for mobileNumber: {}", mobileNumber);
            return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED)
                    .body(new ResponseDTO(CardsConstants.STATUS_417 , CardsConstants.MESSAGE_417_DELETE));

        }
    }

    @Operation(
            summary = "Get Build information",
            description = "Get Build information that is deployed into cards microservice"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            )
    }
    )
    @Bulkhead(name="getBuildInfo",fallbackMethod = "getBuildInfoFallback")
    @GetMapping("/build-info")
    public ResponseEntity<String> getBuildInfo() throws InterruptedException{
        logger.debug("getBuildInfo() method invoked");
        Thread.sleep(6000);
        return ResponseEntity.status(HttpStatus.OK)
                .body(buildInfo);
    }

    public ResponseEntity<String> getBuildInfoFallback(Throwable throwable) {
        logger.debug("getBuildInfoFallback method invoked");
        return ResponseEntity.status(HttpStatus.OK)
                .body("GetBuildInfo API Fallback - Too many concurrent request, please try again later");
    }



    @Operation(
            summary = "Get Java version",
            description = "Get java versions that is installed into cards microservice"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            )
    }
    )
    @GetMapping("/java-version")
    public ResponseEntity<String> getJavaVersion(){
        return ResponseEntity.status(HttpStatus.OK)
                .body(environment.getProperty("JAVA_HOME"));
    }

    @Operation(
            summary = "Get contact info",
            description = "Contact info details in case of any issues"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            )
    }
    )
    @GetMapping("/contact-info")
    public ResponseEntity<CardsContactInfoDTO> getContactInfo(){
        return ResponseEntity.status(HttpStatus.OK)
                .body(cardsContactInfoDTO);
    }
}
