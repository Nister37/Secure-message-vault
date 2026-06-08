const dateTimeFormatter = new Intl.DateTimeFormat(undefined, {
    dateStyle: "medium",
    timeStyle: "short",
});

export function formatDateTime(value) {
    return dateTimeFormatter.format(new Date(value));
}
