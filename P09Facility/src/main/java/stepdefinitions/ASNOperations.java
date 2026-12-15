package stepdefinitions;

import Pages.AsnPage;
import Pages.ItemDetails;
import Pages.ILpnPage;
import Pages.MUPPage;
import com.p09.framework.context.ScenarioContext;
import context.ASNData;
import context.ILPNData;
import context.ItemData;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

public class ASNOperations {

    AsnPage asnPage = new AsnPage();
    MUPPage mupPage = new MUPPage();
    ILpnPage ilpnPage = new ILpnPage();
    @When("user navigates to {string} page")
    public void navigateToASN(String uiName) throws InterruptedException {
        asnPage.navigateToAnyUi(uiName);
    }

    @Then("user creates {int} asn in {string} status with {int} lineItems with {string}")
    public void createASN(
            int asnCnt,
            String status,
            int asnDetailCnt,
            String shippedQtyCnt)
            throws InterruptedException {
        ItemDetails itemDetails = new ItemDetails();
        List<ASNData> createdASNData = new ArrayList<>();
        String[] quantityArray = shippedQtyCnt.split(",");
        List<String> quantities = new ArrayList<>();
        for (String quantity : quantityArray) {
            quantities.add(quantity.trim());
        }
        System.out.println("=================================");
        System.out.println("Total ASNs to Create: " + asnCnt);
        System.out.println("Line Items per ASN: " + asnDetailCnt);
        System.out.println("Quantities: " + quantities);
        System.out.println("=================================");
        for (int i = 0; i < asnCnt; i++) {
            System.out.println("=================================");
            System.out.println("Starting Creating ASN " + (i + 1));
            System.out.println("=================================");
            List<String> items = new ArrayList<>();
            for (int j = 0; j < asnDetailCnt; j++) {

                System.out.println(
                        "Starting Creation of lineItem " + (j + 1)
                );

                items.add(
                        itemDetails.primaryItems.get(j)
                );
            }
            System.out.println(
                    "Items for ASN " + (i + 1) + ": " + items
            );
            String createdAsn =
                    asnPage.provideAsnDetails(
                            items,
                            shippedQtyCnt,
                            i + 1,status
                    );
            System.out.println(
                    "Created ASN " + (i + 1) + ": " + createdAsn
            );
            ASNData asnData =
                    new ASNData(createdAsn);
            for (int j = 0; j < items.size(); j++) {
                String item = items.get(j);
                String quantity = quantities.get(j);
                ItemData itemData =
                        new ItemData(
                                item,
                                quantity
                        );
                asnData.addItem(itemData);
                System.out.println(
                        "Added Item: " + item
                                + " | Qty: " + quantity
                );
            }
            createdASNData.add(asnData);
            System.out.println(
                    "Stored ASN Data: " + createdAsn
            );
        }
        ScenarioContext.set(
                "CreatedASNData",
                createdASNData
        );
        // =========================================================
        // DEBUG OUTPUT
        // =========================================================
        System.out.println("=================================");
        System.out.println("ALL CREATED ASN DATA");
        System.out.println("=================================");
        for (ASNData asnData : createdASNData) {
            System.out.println(
                    "ASN: " + asnData.getAsn()
            );
            System.out.println(
                    "Items:"
            );
            for (ItemData itemData : asnData.getItems()) {
                System.out.println(
                        "  Item: " + itemData.getItem()
                                + " | Qty: "
                                + itemData.getShippedQty()
                );
            }
            System.out.println(
                    "ILPNs: " + asnData.getIlpns()
            );
        }
        System.out.println("=================================");
    }

    @Then("user creates {int} asn in {string} status with {int} lineItems with {string} for vendor {string}")
    public void createVendorSpecificASN(
            int asnCnt,
            String status,
            int asnDetailCnt,
            String shippedQtyCnt,
            String vendorName)
            throws InterruptedException {

        // =========================================================
        // VALIDATE INPUT
        // =========================================================

        if (asnCnt <= 0) {
            throw new IllegalArgumentException(
                    "ASN count must be greater than 0"
            );
        }

        if (asnDetailCnt <= 0) {
            throw new IllegalArgumentException(
                    "Line item count must be greater than 0"
            );
        }

        if (vendorName == null || vendorName.isBlank()) {
            throw new IllegalArgumentException(
                    "Vendor name cannot be null or empty"
            );
        }

        vendorName = vendorName.trim();

        ItemDetails itemDetails = new ItemDetails();

        // =========================================================
        // VALIDATE ITEMS
        // =========================================================

        if (itemDetails.primaryItems.size() < asnDetailCnt) {
            throw new IllegalArgumentException(
                    "Not enough items available in primaryItems. "
                            + "Required: "
                            + asnDetailCnt
                            + ", Available: "
                            + itemDetails.primaryItems.size()
            );
        }

        // =========================================================
        // PARSE QUANTITIES
        // =========================================================

        String[] quantityArray =
                shippedQtyCnt.split(",");

        if (quantityArray.length != asnDetailCnt) {
            throw new IllegalArgumentException(
                    "Line item count ("
                            + asnDetailCnt
                            + ") does not match quantity count ("
                            + quantityArray.length
                            + ")"
            );
        }

        List<String> quantities =
                new ArrayList<>();

        for (String quantity : quantityArray) {

            if (quantity == null || quantity.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Quantity cannot be empty"
                );
            }

            quantities.add(quantity.trim());
        }

        // =========================================================
        // STORE VENDOR
        //
        // This is the value coming directly from Feature File.
        // =========================================================

        ScenarioContext.set(
                "VendorName",
                vendorName
        );

        // =========================================================
        // CREATE ASN DATA LIST
        // =========================================================

        List<ASNData> createdASNData =
                new ArrayList<>();

        System.out.println("=================================");
        System.out.println("VENDOR SPECIFIC ASN CREATION");
        System.out.println("=================================");
        System.out.println("Total ASNs to Create: " + asnCnt);
        System.out.println("Line Items per ASN: " + asnDetailCnt);
        System.out.println("Quantities: " + quantities);
        System.out.println("Vendor: " + vendorName);
        System.out.println("=================================");

        // =========================================================
        // CREATE EACH ASN
        // =========================================================

        for (int i = 0; i < asnCnt; i++) {

            System.out.println("=================================");
            System.out.println(
                    "Starting Creating Vendor ASN "
                            + (i + 1)
                            + " of "
                            + asnCnt
            );
            System.out.println("=================================");

            // =====================================================
            // GET ITEMS FOR CURRENT ASN
            // =====================================================

            List<String> items =
                    new ArrayList<>();

            for (int j = 0; j < asnDetailCnt; j++) {

                System.out.println(
                        "Starting Creation of lineItem "
                                + (j + 1)
                );

                items.add(
                        itemDetails.primaryItems.get(j)
                );
            }

            System.out.println(
                    "Items for ASN "
                            + (i + 1)
                            + ": "
                            + items
            );

            // =====================================================
            // CREATE VENDOR SPECIFIC ASN
            // =====================================================

            String createdAsn =
                    asnPage.provideVendorSpecificAsnDetails(
                            items,
                            shippedQtyCnt,
                            i + 1,
                            status,
                            vendorName
                    );

            System.out.println(
                    "Created ASN "
                            + (i + 1)
                            + ": "
                            + createdAsn
            );

            // =====================================================
            // CREATE ASN DATA
            // =====================================================

            ASNData asnData =
                    new ASNData(createdAsn);

            // =====================================================
            // STORE ITEM DATA
            // =====================================================

            for (int j = 0; j < items.size(); j++) {

                String item =
                        items.get(j);

                String quantity =
                        quantities.get(j);

                ItemData itemData =
                        new ItemData(
                                item,
                                quantity
                        );

                asnData.addItem(itemData);

                System.out.println(
                        "Added Item: "
                                + item
                                + " | Qty: "
                                + quantity
                );
            }

            // =====================================================
            // ADD ASN TO COMPLETE ASN LIST
            // =====================================================

            createdASNData.add(asnData);

            System.out.println(
                    "Stored ASN Data: "
                            + createdAsn
            );
        }

        // =========================================================
        // STORE ALL ASN DATA
        // =========================================================

        ScenarioContext.set(
                "CreatedASNData",
                createdASNData
        );

        // =========================================================
        // DEBUG OUTPUT
        // =========================================================

        System.out.println("=================================");
        System.out.println("ALL CREATED VENDOR ASN DATA");
        System.out.println("=================================");
        System.out.println(
                "Vendor: "
                        + ScenarioContext.get("VendorName")
        );

        for (ASNData asnData :
                createdASNData) {

            System.out.println(
                    "ASN: "
                            + asnData.getAsn()
            );

            System.out.println("Items:");

            for (ItemData itemData :
                    asnData.getItems()) {

                System.out.println(
                        "  Item: "
                                + itemData.getItem()
                                + " | Qty: "
                                + itemData.getShippedQty()
                );
            }

            System.out.println(
                    "ILPNs: "
                            + asnData.getIlpns()
            );
        }

        System.out.println("=================================");
    }


    @Then("user creates {int} lpnLvlAsn in {string} status with {int} lineItems with {string}")
    public void userCreatesLpnLvlAsn(
            int asnCnt,
            String status,
            int numberOfLineItems,
            String shippedQty) throws Exception {

        if (asnCnt <= 0) {
            throw new IllegalArgumentException(
                    "ASN count must be greater than 0"
            );
        }

        if (numberOfLineItems <= 0) {
            throw new IllegalArgumentException(
                    "Line item count must be greater than 0"
            );
        }

        ItemDetails itemDetails =
                new ItemDetails();


        if (itemDetails.lpnLevelItems.size()
                < numberOfLineItems) {

            throw new IllegalArgumentException(
                    "Not enough items available in lpnLevelItems. "
                            + "Required: "
                            + numberOfLineItems
                            + ", Available: "
                            + itemDetails.primaryItems.size()
            );
        }

        String[] quantityArray =
                shippedQty.split(",");


        if (quantityArray.length
                != numberOfLineItems) {

            throw new IllegalArgumentException(
                    "Line item count ("
                            + numberOfLineItems
                            + ") does not match quantity count ("
                            + quantityArray.length
                            + ")"
            );
        }

        List<String> quantities =
                new ArrayList<>();
        for (String quantity : quantityArray) {

            quantities.add(
                    quantity.trim()
            );
        }
        List<ASNData> createdASNData =
                new ArrayList<>();
        System.out.println(
                "========================================"
        );
        System.out.println(
                "Creating LPN Level ASNs"
        );
        System.out.println(
                "Total ASNs: "
                        + asnCnt
        );
        System.out.println(
                "Status: "
                        + status
        );

        System.out.println(
                "Line Items per ASN: "
                        + numberOfLineItems
        );

        System.out.println(
                "Quantities: "
                        + quantities
        );

        System.out.println(
                "========================================"
        );


        // =========================================================
        // CREATE MULTIPLE LPN LEVEL ASNs
        // =========================================================

        for (int asnIndex = 0;
             asnIndex < asnCnt;
             asnIndex++) {


            System.out.println(
                    "========================================"
            );

            System.out.println(
                    "Starting LPN Level ASN "
                            + (asnIndex + 1)
                            + " of "
                            + asnCnt
            );

            System.out.println(
                    "========================================"
            );


            // =====================================================
            // GET ITEMS FOR CURRENT ASN
            // =====================================================

            List<String> items =
                    new ArrayList<>();


            for (int itemIndex = 0;
                 itemIndex < numberOfLineItems;
                 itemIndex++) {

                items.add(
                        itemDetails.lpnLevelItems.get(itemIndex)
                );
            }


            System.out.println(
                    "Items for ASN "
                            + (asnIndex + 1)
                            + ": "
                            + items
            );


            System.out.println(
                    "Quantities for ASN "
                            + (asnIndex + 1)
                            + ": "
                            + quantities
            );


            // =====================================================
            // CALL LPN LEVEL ASN API
            // =====================================================

            String response =
                    asnPage.createLpnLevelAsn(
                            items,
                            shippedQty
                    );


            // =====================================================
            // PRINT API RESPONSE
            // =====================================================

            System.out.println(
                    "LPN Level ASN API Response for ASN "
                            + (asnIndex + 1)
                            + ":"
            );

            System.out.println(response);


            // =====================================================
            // PARSE RESPONSE
            // =====================================================

            io.restassured.path.json.JsonPath jsonPath =
                    new io.restassured.path.json.JsonPath(
                            response
                    );


            // =====================================================
            // VALIDATE API SUCCESS
            // =====================================================

            Boolean success =
                    jsonPath.getBoolean("success");


            if (!Boolean.TRUE.equals(success)) {

                throw new AssertionError(
                        "LPN Level ASN creation failed for ASN "
                                + (asnIndex + 1)
                                + ".\n"
                                + response
                );
            }


            // =====================================================
            // GET ASN ID
            // =====================================================

            String createdAsnId =
                    jsonPath.getString(
                            "data.AsnId"
                    );


            if (createdAsnId == null
                    || createdAsnId.isBlank()) {

                throw new AssertionError(
                        "ASN ID was not returned for ASN "
                                + (asnIndex + 1)
                                + ".\n"
                                + response
                );
            }


            // =====================================================
            // GET ILPN IDs
            // =====================================================

            List<String> ilpnIds =
                    jsonPath.getList(
                            "data.Lpn.LpnId",
                            String.class
                    );


            // =====================================================
            // VALIDATE ILPN COUNT
            // =====================================================

            if (ilpnIds == null
                    || ilpnIds.size()
                    != numberOfLineItems) {

                throw new AssertionError(
                        "Expected "
                                + numberOfLineItems
                                + " ILPNs for ASN "
                                + createdAsnId
                                + " but API returned "
                                + (ilpnIds == null
                                ? 0
                                : ilpnIds.size())
                                + "\n"
                                + response
                );
            }


            // =====================================================
            // CREATE ASN DATA
            // =====================================================

            ASNData lpnLevelAsnData =
                    new ASNData(
                            createdAsnId
                    );


            // =====================================================
            // STORE ITEMS + ILPNs
            // =====================================================

            for (int itemIndex = 0;
                 itemIndex < ilpnIds.size();
                 itemIndex++) {


                String ilpnId =
                        ilpnIds.get(itemIndex);


                String item =
                        items.get(itemIndex);


                String quantity =
                        quantities.get(itemIndex);


                // =================================================
                // CREATE ITEM DATA
                // =================================================

                ItemData itemData =
                        new ItemData(
                                item,
                                quantity
                        );


                lpnLevelAsnData.addItem(
                        itemData
                );


                // =================================================
                // CREATE ILPN DATA
                // =================================================

                ILPNData ilpnData =
                        new ILPNData(
                                ilpnId
                        );


                ilpnData.addItem(
                        itemData
                );


                lpnLevelAsnData.addIlpn(
                        ilpnData
                );


                // =================================================
                // STORE INDIVIDUAL LPN
                //
                // Global numbering across all created ASNs
                // =================================================

                int globalLpnNumber =
                        (asnIndex * numberOfLineItems)
                                + itemIndex
                                + 1;


                ScenarioContext.set(
                        "Created LPN Level ILPN "
                                + globalLpnNumber,
                        ilpnId
                );


                System.out.println(
                        "ASN: "
                                + createdAsnId
                                + " | ILPN "
                                + (itemIndex + 1)
                                + ": "
                                + ilpnId
                                + " | Item: "
                                + item
                                + " | Qty: "
                                + quantity
                );
            }


            // =====================================================
            // STORE CURRENT LPN LEVEL ASN DATA
            // =====================================================

            ScenarioContext.set(
                    "Created LPN Level ASN "
                            + (asnIndex + 1),
                    createdAsnId
            );


            // =====================================================
            // KEEP FIRST ASN FOR BACKWARD COMPATIBILITY
            // =====================================================

            if (asnIndex == 0) {

                ScenarioContext.set(
                        "Created LPN Level ASN",
                        createdAsnId
                );
            }


            // =====================================================
            // ADD CURRENT ASN TO COMPLETE ASN LIST
            // =====================================================

            createdASNData.add(
                    lpnLevelAsnData
            );


            System.out.println(
                    "Stored LPN Level ASN Data: "
                            + createdAsnId
            );


            System.out.println(
                    "Completed LPN Level ASN "
                            + (asnIndex + 1)
                            + ": "
                            + createdAsnId
            );
        }


        // =========================================================
        // STORE ALL ASN DATA
        // =========================================================

        ScenarioContext.set(
                "CreatedASNData",
                createdASNData
        );


        // =========================================================
        // FINAL OUTPUT
        // =========================================================

        System.out.println(
                "========================================"
        );

        System.out.println(
                "ALL LPN LEVEL ASNs CREATED SUCCESSFULLY"
        );

        System.out.println(
                "Total ASNs: "
                        + createdASNData.size()
        );

        System.out.println(
                "========================================"
        );


        for (ASNData asnData :
                createdASNData) {

            System.out.println(
                    "ASN: "
                            + asnData.getAsn()
            );

            System.out.println(
                    "Items: "
                            + asnData.getItems()
            );

            System.out.println(
                    "ILPNs: "
                            + asnData.getIlpns()
            );
        }


        System.out.println(
                "========================================"
        );
    }



    // =========================================================
    // SUGGESTED PUTAWAY - BATCH PROCESSING
    // =========================================================

    private static final int ILPN_BATCH_SIZE = 5;

    @When("user executes ILPN Search API for item {string} using whole batch {string} and count {string}")
    public void executeInitialSuggestedPutawaySearch(
            String itemId,
            String processWholeBatch,
            String howManyIlpnsToProcess) throws Exception {

        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Suggested Putaway item must not be blank.");
        }

        boolean wholeBatch = Boolean.parseBoolean(processWholeBatch.trim());
        int targetCount = Integer.parseInt(howManyIlpnsToProcess.trim());

        if (!wholeBatch && targetCount <= 0) {
            throw new IllegalArgumentException(
                    "HowManyIlpnsToProcess must be greater than zero when ProcessWholeBatch is false.");
        }

        ScenarioContext.set("SuggestedPutawayItem", itemId.trim());
        ScenarioContext.set("SuggestedPutawayProcessWholeBatch", wholeBatch);
        ScenarioContext.set("SuggestedPutawayTargetCount", targetCount);
        ScenarioContext.set("SuggestedPutawayProcessedILPNs", new ArrayList<String>());
        ScenarioContext.set("SuggestedPutawayFetchedILPNs", new java.util.LinkedHashSet<String>());
        ScenarioContext.set("SuggestedPutawayExpectedLocations", new LinkedHashMap<String, String>());

        List<String> results = asnPage.searchSuggestedPutawayIlpns(itemId.trim());
        ScenarioContext.set("SuggestedPutawayLatestSearchILPNs", results);
        ScenarioContext.set("SuggestedPutawayInitialTotalCount",
                asnPage.getSuggestedPutawaySearchTotalCount());

        System.out.println("Initial Suggested Putaway search completed."
                + " | Item=" + itemId
                + " | totalCount=" + asnPage.getSuggestedPutawaySearchTotalCount()
                + " | Returned ILPNs=" + results.size()
                + " | ProcessWholeBatch=" + wholeBatch
                + " | TargetCount=" + targetCount);
    }

    @Then("user reads totalCount from the Suggested Putaway search response")
    public void readSuggestedPutawayTotalCount() {
        int totalCount = asnPage.getSuggestedPutawaySearchTotalCount();
        ScenarioContext.set("SuggestedPutawayInitialTotalCount", totalCount);
        System.out.println("Suggested Putaway API header.totalCount = " + totalCount);
    }

    @io.cucumber.java.en.And("user fetches the first Suggested Putaway ILPN batch")
    public void fetchFirstSuggestedPutawayBatch() {
        List<String> firstSearchResults = getContextList("SuggestedPutawayLatestSearchILPNs");
        List<String> batch = selectNextSuggestedPutawayBatch(firstSearchResults);
        ScenarioContext.set("SuggestedPutawayCurrentBatch", batch);
        System.out.println("First Suggested Putaway batch: " + batch);
    }

    @io.cucumber.java.en.And("user processes the current Suggested Putaway ILPN batch with reason code {string} and destination location {string}")
    public void processCurrentSuggestedPutawayBatch(
            String reasonCode,
            String destinationLocation) throws Exception {

        if (reasonCode == null || reasonCode.isBlank()) {
            throw new IllegalArgumentException("Suggested Putaway reason code must not be blank.");
        }
        if (destinationLocation == null || destinationLocation.isBlank()) {
            throw new IllegalArgumentException("Suggested Putaway destination location must not be blank.");
        }

        ScenarioContext.set("SuggestedPutawayReasonCode", reasonCode.trim());
        ScenarioContext.set("SuggestedPutawayDestination", destinationLocation.trim());

        List<String> currentBatch = getContextList("SuggestedPutawayCurrentBatch");
        int initialTotalCount = getContextInt("SuggestedPutawayInitialTotalCount", 0);

        // Creation is deferred until the destination is known. Create exactly one ILPN
        // only when the initial search returned zero eligible ILPNs.
        if (currentBatch.isEmpty() && initialTotalCount == 0
                && getContextList("SuggestedPutawayProcessedILPNs").isEmpty()) {
            String createdIlpn = asnPage.createSuggestedPutawayIlpn(
                    getContextString("SuggestedPutawayItem"), destinationLocation.trim());
            System.out.println("No eligible ILPNs were found initially. Created one ILPN: " + createdIlpn);

            List<String> refreshedResults = asnPage.searchSuggestedPutawayIlpns(
                    getContextString("SuggestedPutawayItem"));
            ScenarioContext.set("SuggestedPutawayLatestSearchILPNs", refreshedResults);
            currentBatch = selectNextSuggestedPutawayBatch(refreshedResults);
            ScenarioContext.set("SuggestedPutawayCurrentBatch", currentBatch);

            if (currentBatch.isEmpty()) {
                throw new AssertionError(
                        "Suggested Putaway search returned no eligible ILPN after creating ILPN "
                                + createdIlpn + ". The created ILPN was not selected as a fallback.");
            }
        }

        processSuggestedPutawayBatch(currentBatch);
    }

    @When("user executes the Suggested Putaway ILPN Search API again")
    public void executeSuggestedPutawaySearchAgain() throws Exception {
        List<String> results = asnPage.searchSuggestedPutawayIlpns(
                getContextString("SuggestedPutawayItem"));
        ScenarioContext.set("SuggestedPutawayLatestSearchILPNs", results);
        System.out.println("Suggested Putaway re-search completed."
                + " | totalCount=" + asnPage.getSuggestedPutawaySearchTotalCount()
                + " | Returned ILPNs=" + results.size());
    }

    @io.cucumber.java.en.And("user fetches the next eligible Suggested Putaway ILPN batch")
    public void fetchNextSuggestedPutawayBatch() {
        List<String> results = getContextList("SuggestedPutawayLatestSearchILPNs");
        List<String> batch = selectNextSuggestedPutawayBatch(results);
        ScenarioContext.set("SuggestedPutawayCurrentBatch", batch);
        System.out.println("Next Suggested Putaway batch: " + batch);
    }

    @io.cucumber.java.en.And("user repeats Suggested Putaway batch processing until the processing condition is met")
    public void repeatSuggestedPutawayBatchProcessing() throws Exception {
        int safetyCounter = 0;

        while (!isSuggestedPutawayProcessingComplete()) {
            List<String> batch = getContextList("SuggestedPutawayCurrentBatch");
            if (batch.isEmpty()) {
                break;
            }

            processSuggestedPutawayBatch(batch);

            if (isSuggestedPutawayProcessingComplete()) {
                break;
            }

            List<String> refreshedResults = asnPage.searchSuggestedPutawayIlpns(
                    getContextString("SuggestedPutawayItem"));
            ScenarioContext.set("SuggestedPutawayLatestSearchILPNs", refreshedResults);

            List<String> nextBatch = selectNextSuggestedPutawayBatch(refreshedResults);
            ScenarioContext.set("SuggestedPutawayCurrentBatch", nextBatch);

            if (nextBatch.isEmpty()) {
                break;
            }

            safetyCounter++;
            if (safetyCounter > 1000) {
                throw new AssertionError("Suggested Putaway stopped because the batch safety limit was exceeded.");
            }
        }

        System.out.println("Suggested Putaway batch processing finished."
                + " | Processed=" + getContextList("SuggestedPutawayProcessedILPNs").size()
                + " | WholeBatch=" + getContextBoolean("SuggestedPutawayProcessWholeBatch"));
    }

    @Then("user verifies all Suggested Putaway ILPNs and their locations in the UI")
    public void verifyAllSuggestedPutawayIlpnsAndLocations() throws InterruptedException {
        Map<String, String> expectedLocations = getContextMap("SuggestedPutawayExpectedLocations");
        List<String> processedIlpns = getContextList("SuggestedPutawayProcessedILPNs");

        if (processedIlpns.isEmpty() || expectedLocations.isEmpty()) {
            throw new AssertionError("No Suggested Putaway ILPNs were successfully processed; UI verification cannot continue.");
        }

        ilpnPage.filterAndVerifySuggestedPutawayILPN(expectedLocations);
        System.out.println("Suggested Putaway UI verification completed for "
                + processedIlpns.size() + " ILPN(s): " + processedIlpns);
    }

    private void processSuggestedPutawayBatch(List<String> batch) throws Exception {
        if (batch == null || batch.isEmpty()) {
            return;
        }

        String destinationLocation = getContextString("SuggestedPutawayDestination");
        String reasonCode = getContextString("SuggestedPutawayReasonCode");
        List<String> processed = getContextList("SuggestedPutawayProcessedILPNs");
        Map<String, String> expectedLocations = getContextMap("SuggestedPutawayExpectedLocations");

        try {
            // Open WM Mobile and the transaction once for this batch.
            mupPage.startSuggestedPutawaySession();

            for (String ilpn : batch) {
                if (isSuggestedPutawayProcessingComplete()) {
                    break;
                }
                if (ilpn == null || ilpn.isBlank() || processed.contains(ilpn)) {
                    continue;
                }

                // Process each ILPN in the existing transaction without reopening WM Mobile.
                mupPage.processSuggestedPutawayILPN(ilpn, destinationLocation, reasonCode);
                processed.add(ilpn);
                expectedLocations.put(ilpn, destinationLocation);

                ScenarioContext.set("SuggestedPutawayProcessedILPNs", processed);
                ScenarioContext.set("SuggestedPutawayExpectedLocations", expectedLocations);

                System.out.println("Suggested Putaway completed for ILPN: " + ilpn);
            }
        } finally {
            // Safe to call even if opening WM Mobile or the transaction failed partway through.
            mupPage.closeSuggestedPutawaySession();
        }
    }

    private List<String> selectNextSuggestedPutawayBatch(List<String> searchResults) {
        List<String> batch = new ArrayList<>();
        java.util.Set<String> fetched = getContextSet("SuggestedPutawayFetchedILPNs");
        List<String> processed = getContextList("SuggestedPutawayProcessedILPNs");

        int remaining = Integer.MAX_VALUE;
        if (!getContextBoolean("SuggestedPutawayProcessWholeBatch")) {
            remaining = getContextInt("SuggestedPutawayTargetCount", 0) - processed.size();
        }

        if (remaining <= 0) {
            ScenarioContext.set("SuggestedPutawayFetchedILPNs", fetched);
            return batch;
        }

        if (searchResults != null) {
            for (String ilpn : searchResults) {
                if (ilpn == null || ilpn.isBlank() || fetched.contains(ilpn) || processed.contains(ilpn)) {
                    continue;
                }
                batch.add(ilpn);
                fetched.add(ilpn);
                if (batch.size() >= Math.min(ILPN_BATCH_SIZE, remaining)) {
                    break;
                }
            }
        }

        int apiTotalCount = asnPage.getSuggestedPutawaySearchTotalCount();
        if (batch.isEmpty() && apiTotalCount > 0 && !isSuggestedPutawayProcessingComplete()) {
            throw new AssertionError(
                    "Suggested Putaway API reports totalCount=" + apiTotalCount
                            + " but returned no new ILPN IDs. The search may be returning stale or paginated results.");
        }

        ScenarioContext.set("SuggestedPutawayFetchedILPNs", fetched);
        return batch;
    }

    private boolean isSuggestedPutawayProcessingComplete() {
        if (getContextBoolean("SuggestedPutawayProcessWholeBatch")) {
            return false;
        }
        int target = getContextInt("SuggestedPutawayTargetCount", 0);
        return getContextList("SuggestedPutawayProcessedILPNs").size() >= target;
    }

    @SuppressWarnings("unchecked")
    private List<String> getContextList(String key) {
        Object value = ScenarioContext.get(key);
        return value instanceof List<?> ? (List<String>) value : new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    private java.util.Set<String> getContextSet(String key) {
        Object value = ScenarioContext.get(key);
        return value instanceof java.util.Set<?> ? (java.util.Set<String>) value
                : new java.util.LinkedHashSet<>();
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> getContextMap(String key) {
        Object value = ScenarioContext.get(key);
        return value instanceof Map<?, ?> ? (Map<String, String>) value : new LinkedHashMap<>();
    }

    private String getContextString(String key) {
        return ScenarioContext.getString(key);
    }

    private int getContextInt(String key, int defaultValue) {
        Object value = ScenarioContext.get(key);
        return value instanceof Number ? ((Number) value).intValue()
                : value == null ? defaultValue : Integer.parseInt(value.toString());
    }

    private boolean getContextBoolean(String key) {
        Object value = ScenarioContext.get(key);
        return value instanceof Boolean ? (Boolean) value
                : value != null && Boolean.parseBoolean(value.toString());
    }

}
