package logic;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("PREMIUM")
public final class PremiumUser extends RegisteredUser {

	private boolean subscription;

    public PremiumUser(boolean subscription) {
        this.subscription = subscription;
        settings.setAdsEnabled(false);
    }

    public void customizeAppearance() {

	}

	public void customizeSounds() {

	}

	public void removeAds() {

	}

}
