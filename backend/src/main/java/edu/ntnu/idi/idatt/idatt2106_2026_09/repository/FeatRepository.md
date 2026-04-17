Example of a Repository class

```
/**
 * Repository for {entity} persistence operations.
 * Provides query methods used by etc. workflows.
 */
@Repository
public interface FeatRepository extends JpaRepository<Entity,{Entity's Key}}> {

    Optional<Entity> findByETC(Entity's key param);
}

```