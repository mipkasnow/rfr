package io.student.rangiffler.test.profile;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.CountryCatalog;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.LandingPage;
import io.student.rangiffler.ui.page.ProfilePage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceAccessMode;
import org.junit.jupiter.api.parallel.ResourceLock;

@UiTest
@DisplayName("Справочник стран: чтение")
class CountryListReadTest {
    @Test
    @ResourceLock(value = "rangiffler-api.country", mode = ResourceAccessMode.READ)
    @DisplayName("Список стран профиля совпадает со справочником")
    void profileCountryListMatchesCatalog(Page page, @User TestUser user) {
        ProfilePage profile = openProfile(page, user);
        profile.openCountries();
        profile.checkThatCountryListed("Russian Federation");
        profile.checkThatCountryListed("France");
        profile.checkThatCountryListed("Germany");
        profile.checkThatCountryListed("Togo");
        profile.checkThatCountryCount(CountryCatalog.size());
    }

    private static ProfilePage openProfile(Page page, TestUser user) {
        return new LandingPage(page).open()
                .clickLogin()
                .fillLoginForm(user.username(), user.password())
                .clickSignIn()
                .clickProfile();
    }
}
