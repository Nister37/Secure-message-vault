const dateTimeFormatter = new Intl.DateTimeFormat(undefined, {
    dateStyle: "medium",
    timeStyle: "short",
});

export function formatDateTime(value: string | number | Date): string {
    return dateTimeFormatter.format(new Date(value));
}
