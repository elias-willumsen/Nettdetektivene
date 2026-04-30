package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop;

import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.util.UUID;

/**
 * JPA entity representing the state of a stop point.
 * This, unlike the other stop point related entities,
 * can provide meaningful data without the user.
 * That is because it simply contains all the stops that are stored.
 */
@Entity
@Table(
        name = "path_stops"
)
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class StopPointStripped {

  /**
   * ID stored as UUID for each stop.
   * Stored as 16 bytes in DB.
   */
  @Id
  private UUID id;

  /**
   * Title is the name of the stop. This is what that will be displayed on the map.
   * Max length is 60 characters.
   */
  @NotBlank
  @Size(max = ValidationConstants.TITLE_MAX)
  @Setter(AccessLevel.NONE)
  @Column(name = "title", updatable = false, length = ValidationConstants.TITLE_MAX)
  private String title;

  /**
   * assetUrl is a hyperlink reference to the public folder in the frontend.
   * There are no real connections between backend and this URL, only in frontend.
   * Max length is 100 characters.
   */
  @NotBlank
  @Size(max=ValidationConstants.ASSET_NAME_MAX)
  @Setter
  @Column(name = "asset_url", updatable = false, length = ValidationConstants.ASSET_NAME_MAX)
  private String assetUrl;

  /**
   * Sort order is used to make sure the stops are sorted before being sent as JSON with API call.
   */
  @Column(name = "sort_order", updatable = false)
  private int sortOrder;
}
