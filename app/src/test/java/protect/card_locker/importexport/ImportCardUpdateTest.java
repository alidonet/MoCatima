package protect.card_locker.importexport;

import static org.junit.Assert.*;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import androidx.test.core.app.ApplicationProvider;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import java.util.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import protect.card_locker.*;

@RunWith(RobolectricTestRunner.class)
public class ImportCardUpdateTest {
    private Context context;
    private SQLiteDatabase database;
    @Before public void setup() {
        context = ApplicationProvider.getApplicationContext();
        database = TestHelpers.getEmptyDb(context).getWritableDatabase();
    }
    private int insert(String number) {
        LoyaltyCard c = new LoyaltyCard();
        c.cardId = number;
        return (int) DBHelper.insertLoyaltyCard(database, context, "Old", "", null, null,
                c.balance, null, number, null, null, c.barcodeEncoding, null, 0, null, 0);
    }
    private LoyaltyCard card(int id, String number) {
        LoyaltyCard c = new LoyaltyCard();
        c.id = id;
        c.cardId = number;
        c.store = "Old";
        c.note = "Imported note";
        c.starStatus = 1;
        return c;
    }
    @Test public void catimaUpdatesByNumberAndNameAndRemapsGroupsAndImages() throws Exception {
        int id = insert("00123");
        LoyaltyCard c = card(id + 100, "00123");
        CatimaImporter.ImportedData data = new CatimaImporter.ImportedData(
                Collections.singletonList(c), Collections.singletonList("Imported"),
                Collections.singletonList(new AbstractMap.SimpleEntry<>(c.id, "Imported")));
        Map<Integer, Integer> map = new CatimaImporter().saveAndDeduplicate(context, database, data, Collections.emptyMap());
        assertEquals(Integer.valueOf(id), map.get(c.id));
        assertEquals(Utils.getCardImageFileName(id, ImageLocationType.front), Utils.getRenamedCardImageFileName(Utils.getCardImageFileName(c.id, ImageLocationType.front), map));
        assertEquals(1, DBHelper.getLoyaltyCardCount(database));
        assertEquals("Imported note", DBHelper.getLoyaltyCard(context, database, id).note);
        assertEquals(1, DBHelper.getLoyaltyCardGroups(database, id).size());
    }
    @Test public void otherFormatsUpdateInsteadOfInserting() {
        int id = insert("123");
        LoyaltyCard c = card(-1, "123");
        new FidmeImporter().saveAndDeduplicate(context, database,
                new FidmeImporter.ImportedData(Collections.singletonList(c)));
        c.note = "Voucher update";
        new VoucherVaultImporter().saveAndDeduplicate(context, database,
                new VoucherVaultImporter.ImportedData(Collections.singletonList(c)));
        assertEquals(1, DBHelper.getLoyaltyCardCount(database));
        assertEquals("Voucher update", DBHelper.getLoyaltyCard(context, database, id).note);
    }
    @Test public void matchingIsExactAndEmptyNumbersAreNotMerged() {
        insert("00123");
        insert("");
        insert("AbC");
        assertNull(ImportedCardMatcher.find(context, database, card(-1, "123")));
        assertNull(ImportedCardMatcher.find(context, database, card(-1, "")));
        assertNull(ImportedCardMatcher.find(context, database, card(-1, "abc")));
        assertNotNull(ImportedCardMatcher.find(context, database, card(-1, "00123")));
    }
    @Test public void conflictingInternalIdDoesNotOverwriteAnotherNumber() throws Exception {
        int id = insert("123");
        LoyaltyCard c = card(id, "456");
        new CatimaImporter().saveAndDeduplicate(context, database,
                new CatimaImporter.ImportedData(Collections.singletonList(c), Collections.emptyList(), Collections.emptyList()),
                Collections.emptyMap());
        assertEquals(2, DBHelper.getLoyaltyCardCount(database));
        assertEquals("123", DBHelper.getLoyaltyCard(context, database, id).cardId);
    }
    @Test public void sameNumberWithDifferentNameIsSeparateAndReimportUpdatesIt() throws Exception {
        int id = insert("123");
        LoyaltyCard c = card(id, "123");
        c.store = "Another store";
        CatimaImporter.ImportedData data = new CatimaImporter.ImportedData(
                Collections.singletonList(c), Collections.emptyList(), Collections.emptyList());
        CatimaImporter importer = new CatimaImporter();
        Map<Integer, Integer> map = importer.saveAndDeduplicate(context, database, data, Collections.emptyMap());
        int newId = map.get(id);
        assertNotEquals(id, newId);
        assertEquals(2, DBHelper.getLoyaltyCardCount(database));
        assertEquals("Old", DBHelper.getLoyaltyCard(context, database, id).store);
        c.note = "Updated second card";
        map = importer.saveAndDeduplicate(context, database, data, Collections.emptyMap());
        assertEquals(Integer.valueOf(newId), map.get(id));
        assertEquals(2, DBHelper.getLoyaltyCardCount(database));
        assertEquals("Updated second card", DBHelper.getLoyaltyCard(context, database, newId).note);
        c.store = "another store";
        assertNull(ImportedCardMatcher.find(context, database, c));
    }
    @Test public void repeatedBackupImportUpdatesInPlace() {
        int id = insert("123");
        ByteArrayOutputStream backup = new ByteArrayOutputStream();
        assertEquals(ImportExportResultType.Success,
                MultiFormatExporter.exportData(context, database, backup, DataFormat.Catima, null).resultType());
        DBHelper.updateLoyaltyCardBalance(database, context, id, new java.math.BigDecimal("99"));
        for (int i = 0; i < 2; i++) {
            assertEquals(ImportExportResultType.Success, MultiFormatImporter.importData(context, database,
                    new ByteArrayInputStream(backup.toByteArray()), DataFormat.Catima, null).resultType());
        }
        assertEquals(1, DBHelper.getLoyaltyCardCount(database));
        assertEquals(0, DBHelper.getLoyaltyCard(context, database, id).balance.signum());
    }
}
