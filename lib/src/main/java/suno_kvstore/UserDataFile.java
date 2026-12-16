package suno_kvstore;

public enum UserDataFile {
    USER_PASSWORD_FILE,
    USER_LOGGED_IN_FILE;

    public String pathString() {
        return switch (this) {
            case USER_PASSWORD_FILE -> "server_files/usr_pswrd";
            case USER_LOGGED_IN_FILE -> "server_files/usr_current_login"; //does not exist yet
        };
    }
}
