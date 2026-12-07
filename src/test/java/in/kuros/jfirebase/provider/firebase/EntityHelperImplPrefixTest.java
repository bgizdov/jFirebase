package in.kuros.jfirebase.provider.firebase;

import static org.junit.jupiter.api.Assertions.assertEquals;

import in.kuros.jfirebase.entity.TestChildClass;
import in.kuros.jfirebase.entity.TestChildClass_;
import in.kuros.jfirebase.entity.TestClass;
import in.kuros.jfirebase.entity.TestClass_;
import in.kuros.jfirebase.metadata.MetadataProcessor;
import in.kuros.jfirebase.metadata.RemoveAttribute;
import in.kuros.jfirebase.metadata.SetAttribute;
import in.kuros.jfirebase.metadata.UpdateAttribute;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Attribute-keyed writes (SetAttribute, UpdateAttribute, RemoveAttribute) build their document
 * path from the key attributes. With a collection prefix it must match the path built from an
 * entity instance, or such writes land in an unprefixed collection.
 */
class EntityHelperImplPrefixTest {

    private final EntityHelper entityHelper = EntityHelper.INSTANCE;

    @BeforeEach
    void setUp() {
        MetadataProcessor.init("in.kuros.jfirebase.entity");
        entityHelper.setCollectionNamePrefix("pre_");
    }

    @AfterEach
    void tearDown() {
        // The helper is a shared singleton: leave it as the other tests expect.
        entityHelper.setCollectionNamePrefix("");
    }

    @Test
    void keyPathOfATopLevelEntityHasThePrefix() {
        final SetAttribute<TestClass> set = SetAttribute.withKeys(TestClass_.testId, "t1")
                .set(TestClass_.testValue, "v");

        final String keyPath = entityHelper.getDocumentPath(SetAttribute.Helper.getKeys(set));

        final TestClass entity = new TestClass();
        entity.setTestId("t1");
        assertEquals("pre_test/t1", keyPath);
        assertEquals(entityHelper.getDocumentPath(entity), keyPath);
    }

    @Test
    void keyPathOfASubCollectionEntityMatchesTheEntityPath() {
        final TestChildClass entity = new TestChildClass();
        entity.setId("c1");
        entity.setTestId("t1");

        final String setPath = entityHelper.getDocumentPath(SetAttribute.Helper.getKeys(
                SetAttribute.withKeys(TestChildClass_.testId, "t1").withKey(TestChildClass_.id, "c1")));
        final String updatePath = entityHelper.getDocumentPath(UpdateAttribute.Helper.getKeys(
                UpdateAttribute.withKeys(TestChildClass_.testId, "t1").withKey(TestChildClass_.id, "c1")));
        final String removePath = entityHelper.getDocumentPath(RemoveAttribute.Helper.getKeys(
                RemoveAttribute.withKeys(TestChildClass_.testId, "t1").withKey(TestChildClass_.id, "c1")));

        assertEquals("pre_test/t1/pre_child/c1", entityHelper.getDocumentPath(entity));
        assertEquals(entityHelper.getDocumentPath(entity), setPath);
        assertEquals(entityHelper.getDocumentPath(entity), updatePath);
        assertEquals(entityHelper.getDocumentPath(entity), removePath);
    }

    @Test
    void withoutAPrefixPathsAreUnchanged() {
        entityHelper.setCollectionNamePrefix("");

        final String keyPath = entityHelper.getDocumentPath(SetAttribute.Helper.getKeys(
                SetAttribute.withKeys(TestChildClass_.testId, "t1").withKey(TestChildClass_.id, "c1")));

        assertEquals("pre_test/t1/child/c1", keyPath);
    }
}
