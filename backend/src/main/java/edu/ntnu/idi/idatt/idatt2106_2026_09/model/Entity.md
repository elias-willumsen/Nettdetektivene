Example of an Entity class

```
/**
* JPA entity representing etc. . .
* Stores etc. . .
*/
@Entity
@Table(
name = "name_of_table",
    uniqueConstraints = @UniqueConstraint(name = "", columnNames = {"", ""})
)
@Getter
@Setter
@NoArgsConstructor
public class Entity {
  
  /** User's username  as primary key  */
  @Id
  @NotBlank
  @Size(max = 50)
  @Setter(AccessLevel.NONE)
  @Column(name = "username", nullable = false, updatable = false, length = 50)
  private String username;

  /** User's hashed password    */
  @NotBlank
  @Size(max = 255)
  @Column(name = "password_hash", nullable = false, length = 255)
  private String passwordHash;
    .
    .
    .
}
```