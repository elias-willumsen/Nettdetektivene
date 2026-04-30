package edu.ntnu.idi.idatt.idatt2106_2026_09.model.game.unlockedStop;

import edu.ntnu.idi.idatt.idatt2106_2026_09.validation.ValidationConstants;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.util.UUID;

/**
 * JPA entity representing the state of a stop point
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
  @Id
  private UUID id;

  @NotBlank
  @Size(max = ValidationConstants.TITLE_MAX)
  @Setter(AccessLevel.NONE)
  @Column(name = "title", updatable = false, length = ValidationConstants.TITLE_MAX)
  private String title;

  @NotBlank
  @Size(max=ValidationConstants.ASSET_NAME_MAX)
  @Setter
  @Column(name = "asset_url", updatable = false, length = ValidationConstants.ASSET_NAME_MAX)
  private String assetUrl;

  @Column(name = "sort_order", updatable = false)
  private int sortOrder;

  public StopPointStripped(UUID id, String title, String assetUrl) {
    this(id, title, assetUrl, 0);
  }
}
