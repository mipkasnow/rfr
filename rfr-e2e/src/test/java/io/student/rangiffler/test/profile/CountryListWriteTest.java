package io.student.rangiffler.test.profile;

import com.microsoft.playwright.Page;
import io.student.rangiffler.data.TestUser;
import io.student.rangiffler.jupiter.annotation.TemporaryCountry;
import io.student.rangiffler.jupiter.annotation.UiTest;
import io.student.rangiffler.jupiter.annotation.User;
import io.student.rangiffler.ui.page.LandingPage;
import io.student.rangiffler.ui.page.ProfilePage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceAccessMode;
import org.junit.jupiter.api.parallel.ResourceLock;

@UiTest
@DisplayName("Справочник стран: запись")
class CountryListWriteTest {
    @Test
    @ResourceLock(value = "rangiffler-api.country", mode = ResourceAccessMode.READ_WRITE)
    @DisplayName("Новая страна справочника появляется в списке профиля")
    void temporaryCountryAppearsInProfileList(Page page,
                                              @User TestUser user,
                                              @TemporaryCountry String country) {
        openProfile(page, user)
                .openCountries()
                .checkThatCountryListed(country);
    }

    private static ProfilePage openProfile(Page page, TestUser user) {
        return new LandingPage(page).open()
                .clickLogin()
                .fillLoginForm(user.username(), user.password())
                .clickSignIn()
                .clickProfile();
    }
}
