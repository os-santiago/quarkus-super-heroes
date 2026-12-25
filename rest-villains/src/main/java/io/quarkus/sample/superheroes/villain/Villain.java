package io.quarkus.sample.superheroes.villain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.panache.common.Sort;

/**
 * JPA entity class for a Villain. Re-used in the API layer.
 */
@Entity
public class Villain extends PanacheEntity {
	@NotNull
	@Size(min = 3, max = 50)
	public String name;

	@Size(max = 255)
	public String otherName;

	@NotNull
	@Positive
	public Integer level;

	public String picture;

	@Column(columnDefinition = "TEXT")
	public String powers;

	/**
	 * Whether the picture is an absolute http or https URL, and so safe to render as a link or image source.
	 */
	public boolean hasSafePicture() {
		if ((this.picture == null) || this.picture.isBlank()) {
			return false;
		}
		try {
			var scheme = new java.net.URI(this.picture.trim()).getScheme();
			return "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
		}
		catch (java.net.URISyntaxException e) {
			return false;
		}
	}

	public static Optional<Villain> findRandom() {
		var countVillains = count();

		if (countVillains > 0) {
			var randomVillain = new Random().nextInt((int) countVillains);
			return findAll().page(randomVillain, 1).firstResultOptional();
		}

		return Optional.empty();
	}

	public static Optional<Villain> findStrongest() {
		return findAll(Sort.by("level", Sort.Direction.Descending)
				.and("id", Sort.Direction.Ascending))
			.firstResultOptional();
	}

	public static Optional<Villain> findWeakest() {
		return findAll(Sort.by("level", Sort.Direction.Ascending)
				.and("id", Sort.Direction.Ascending))
			.firstResultOptional();
	}

  public static List<Villain> findTop(int limit) {
    return findAll(Sort.by("level", Sort.Direction.Descending).and("id", Sort.Direction.Ascending))
      .page(0, limit).list();
  }

  public static List<Villain> findNaughtyList(int limit) {
    return findAll(Sort.by("level", Sort.Direction.Descending).and("name", Sort.Direction.Ascending).and("id", Sort.Direction.Ascending))
      .page(0, limit).list();
  }

  public static List<Villain> listByLevel(int level) {
    return list("level = ?1", Sort.by("name", Sort.Direction.Ascending).and("id", Sort.Direction.Ascending), level);
  }

  public static List<Villain> listAllWhereNameLike(String name) {
    if (name == null) {
      return List.of();
    }
    
    // Escape SQL wildcard characters: %, _, and the escape character itself (\)
    String escapedName = name.toLowerCase()
      .replace("\\", "\\\\")
      .replace("%", "\\%")
      .replace("_", "\\_");
    
    return list("LOWER(name) LIKE CONCAT('%', ?1, '%') ESCAPE '\\'", escapedName);
  }

  public static List<Villain> listByPower(String power) {
    if (power == null) {
      return List.of();
    }
    String escaped = power.toLowerCase()
      .replace("\\", "\\\\")
      .replace("%", "\\%")
      .replace("_", "\\_");
    return list("LOWER(powers) LIKE CONCAT('%', ?1, '%') ESCAPE '\\'", Sort.by("name", Sort.Direction.Ascending).and("id", Sort.Direction.Ascending), escaped);
  }

  public static List<Villain> listPage(String name, int page, int size) {
    var sort = Sort.by("id", Sort.Direction.Ascending);
    if (name == null) {
      return findAll(sort).page(page, size).list();
    }
    String escapedName = name.toLowerCase()
      .replace("\\", "\\\\")
      .replace("%", "\\%")
      .replace("_", "\\_");
    return find("LOWER(name) LIKE CONCAT('%', ?1, '%') ESCAPE '\\'", sort, escapedName).page(page, size).list();
  }

  public static List<Object[]> countByLevel() {
    return getEntityManager()
      .createQuery("select v.level, count(v) from Villain v group by v.level order by v.level asc", Object[].class)
      .getResultList();
  }

  public static long countWhereNameLike(String name) {
    if (name == null) {
      return 0;
    }
    
    // Escape SQL wildcard characters: %, _, and the escape character itself (\)
    String escapedName = name.toLowerCase()
      .replace("\\", "\\\\")
      .replace("%", "\\%")
      .replace("_", "\\_");
    
    return count("LOWER(name) LIKE CONCAT('%', ?1, '%') ESCAPE '\\'", escapedName);
  }

	@Override
	/* prettier-ignore */
	public String toString() {
		return (
			"Villain{" +
				"id=" + this.id +
				", name='" + sanitize(this.name) + '\'' +
				", otherName='" + sanitize(this.otherName) + '\'' +
				", level=" + this.level +
				", picture='" + sanitize(this.picture) + '\'' +
				", powers='" + sanitize(this.powers) + '\'' +
				'}'
		);
	}

	private static String sanitize(String value) {
		return (value == null) ? null : value.replace('\r', '_').replace('\n', '_');
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Villain villain = (Villain) o;
		return this.id.equals(villain.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.id);
	}
}
