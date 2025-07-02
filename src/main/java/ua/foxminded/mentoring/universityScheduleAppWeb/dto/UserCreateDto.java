package ua.foxminded.mentoring.universityScheduleAppWeb.dto;

import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;

import java.util.Set;

public record UserCreateDto(
        String userName,
        String password,
        Set<String> roles

) {
    public static Builder builder() {
        return  new Builder();
    }

    public static class Builder {
        private String userName;
        private String password;
        private Set<String> roles;


        public Builder userName(String userName){
            this.userName = userName;
            return this;
        }

        public Builder password(String password){
            this.password = password;
            return this;
        }

        public Builder roles(Set<String> roles){
            this.roles = roles;
            return this;
        }

        public UserCreateDto build(){
            return new UserCreateDto(
                    userName,
                    password,
                    roles
            );
        }

    }

}
