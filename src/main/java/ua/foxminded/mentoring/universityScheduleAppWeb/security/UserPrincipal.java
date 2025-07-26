package ua.foxminded.mentoring.universityScheduleAppWeb.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.User;

import java.util.Collection;

public class UserPrincipal implements UserDetails {
    private final Long id;
    private final String userName;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;

    private final boolean enabled;

    public UserPrincipal(Long id, String userName,
                         String password,
                         Collection<? extends GrantedAuthority> authorities,
                         boolean enabled) {
        this.id = id;
        this.userName = userName;
        this.password = password;
        this.authorities = authorities;
        this.enabled = enabled;
    }


    public static  UserPrincipal from(User user, Collection<? extends GrantedAuthority> authorities){
        return new UserPrincipal(
                user.getId(),
                user.getUserName(),
                user.getPassword(),
                authorities,
                true
        );
    }

    public Long getId() {
        return id;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override
    public String getPassword() { return password; }
    @Override
    public String getUsername() { return userName; }
    @Override
    public boolean isAccountNonExpired() { return true; }
    @Override
    public boolean isAccountNonLocked() { return true; }
    @Override
    public boolean isCredentialsNonExpired() { return true; }
    @Override
    public boolean isEnabled() { return enabled; }
}
