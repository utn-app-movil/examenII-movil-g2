1. Crash when opening the list
   Error: UninitializedPropertyAccessException, because SinViewModel used repository (lateinit) before initializing it.

   Solution: the ViewModel creates the repository with RepositoryFactory.
   ![alt text](1.png)

2. Retrofit without endpoints
   Error: SinApiService had no @GET/@POST/@PUT/@DELETE.

   Solution: the 6 endpoints were added, with recordId in GET, PUT and DELETE.
   ![alt text](2.png)

3. Fields different from the API JSON
   Error: the entity used phone, targetPhone and transactionDate, and had no recipientName, so the list came out empty.

   Solution: the entity and the model use originPhone, recipientPhone, recipientName and dateTime.
   ![alt text](3.png)

4. The API rejects the POST
   Error: 400 VALIDATION_ERROR, recipientName is a required field, because the screen did not read it.

   Solution: it is read, validated and loaded when editing.
   ![alt text](4.png)

5. Catalog not saved and fake save
   Error: the catalog was not saved in Room, and save and delete returned success even when the API failed.

   Solution: upsert of banks and limits in Room. Save and delete go straight to the API and report the real failure. createdBy comes from user_session.


6. Future date and unvalidated data
   Error: the API accepted 2027-12-12 21:03, and phones and amount were not validated.

   Solution: 8-digit phones, origin different from recipient, date not later than the current date, and amount not above the daily limit.
   ![alt text](6.png)

7. Editing and deleting with the ID number
   Error: the list passed the ID number and the API needs recordId.

   Solution: recordId is used throughout the whole flow.
   ![alt text](7.png)